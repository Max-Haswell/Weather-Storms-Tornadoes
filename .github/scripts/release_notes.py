#!/usr/bin/env python3
"""Generate styled release notes: changes table + installation steps.

Usage: release_notes.py <owner/repo> <tag> <output_file>

The changes table lists commits between the previous vN tag and HEAD
(all history when there is no previous tag), oldest first, each row
linking to the commit. Always exits 0: a notes-generation glitch must
never block publishing a release jar, so any failure falls back to a
minimal template without the table.
"""
import re
import subprocess
import sys


def git(*args):
    return subprocess.run(
        ["git"] + list(args), capture_output=True, text=True, check=True
    ).stdout


def collect_rows(tag):
    tags = [t.strip() for t in git("tag", "--list", "v*", "--sort=-v:refname").splitlines()]
    tags = [t for t in tags if re.fullmatch(r"v\d+", t)]
    prev = next((t for t in tags if t != tag), None)
    rng = "{}..HEAD".format(prev) if prev else "HEAD"
    log = git("log", "--reverse", "--no-merges", "--pretty=format:%H%x09%s", rng)
    rows = []
    for line in log.splitlines():
        if "\t" not in line:
            continue
        full, subject = line.split("\t", 1)
        subject = " ".join(subject.split()).replace("|", "\\|")
        if len(subject) > 160:
            subject = subject[:157].rstrip() + "…"
        if full and subject:
            rows.append((full.strip(), subject))
    return rows


def main():
    repo, tag, out = sys.argv[1], sys.argv[2], sys.argv[3]
    try:
        rows = collect_rows(tag)
    except Exception as exc:  # never fail the release build on notes
        print("release_notes: fallback ({}), table skipped".format(exc), file=sys.stderr)
        rows = []

    lines = ["## Внесённые изменения", ""]
    if rows:
        lines.append("| # | Описание изменения | Коммит |")
        lines.append("| --- | --- | --- |")
        for i, (full, subject) in enumerate(rows, 1):
            url = "https://github.com/{}/commit/{}".format(repo, full)
            lines.append("| {} | {} | [{}]({}) |".format(i, subject, full[:7], url))
        lines.append("")
    else:
        lines.append("Изменений относительно предыдущего релиза не зафиксировано.")
        lines.append("")

    lines += [
        "## Установка",
        "",
        "1. Скачайте файл `Weather.Storms.Tornadoes-{}.jar` (раздел Assets ниже).".format(tag),
        "2. Поместите его в папку `mods/` профиля Minecraft 1.7.10 (Forge 10.13.0.1180 или новее, Java 8).",
        "3. Библиотеку CoroUtil отдельно устанавливать не нужно — она встроена в jar. Не кладите внешний CoroUtil в `mods/`: будут дубли вложенных модов.",
        "",
    ]

    with open(out, "w", encoding="utf-8") as fh:
        fh.write("\n".join(lines))
    print("release_notes: wrote {} change rows for {}".format(len(rows), tag))


if __name__ == "__main__":
    main()
