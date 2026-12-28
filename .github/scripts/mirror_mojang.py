"""Mirror the legacy Mojang download paths ForgeGradle 1.2 expects.

ForgeGradle 1.2 downloads the client/server jars from
http://s3.amazonaws.com/Minecraft.Download/versions/1.7.10/... which now
returns 404 (Mojang moved to piston-meta/piston-data). The CI workflow maps
s3.amazonaws.com to 127.0.0.1 and serves this directory over plain HTTP, so
the old URLs resolve to the genuine current files.

Usage: mirror_mojang.py <output_root>
Creates: <output_root>/Minecraft.Download/versions/1.7.10/{1.7.10.json,1.7.10.jar,minecraft_server.1.7.10.jar}
"""
import json
import os
import sys
import urllib.request

VERSION = "1.7.10"
MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"


def download(url, dest):
    print("Downloading %s -> %s" % (url, dest))
    with urllib.request.urlopen(url) as resp, open(dest, "wb") as out:
        while True:
            chunk = resp.read(1 << 20)
            if not chunk:
                break
            out.write(chunk)
    print("  %d bytes" % os.path.getsize(dest))


def main():
    if len(sys.argv) != 2:
        print(__doc__)
        return 2
    root = os.path.join(sys.argv[1], "Minecraft.Download", "versions", VERSION)
    os.makedirs(root, exist_ok=True)

    with urllib.request.urlopen(MANIFEST_URL) as resp:
        manifest = json.load(resp)
    entry = next(v for v in manifest["versions"] if v["id"] == VERSION)
    with urllib.request.urlopen(entry["url"]) as resp:
        version_json = json.load(resp)

    with open(os.path.join(root, VERSION + ".json"), "w") as out:
        json.dump(version_json, out)

    download(version_json["downloads"]["client"]["url"], os.path.join(root, VERSION + ".jar"))
    download(version_json["downloads"]["server"]["url"],
             os.path.join(root, "minecraft_server.%s.jar" % VERSION))
    return 0


if __name__ == "__main__":
    sys.exit(main())
