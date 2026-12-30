weather2
========

Minecraft Mod - Localized Weather - A rewrite of weather & tornados with a focus on localized storm systems.

Instead of Minecraft's single global rain flag, Weather2 simulates local storm fronts:
cloud formations accumulate water and temperature, collide and build up through stages —
thunderstorm, high wind, hail, forming tornado — peaking as tornadoes rated **F0–F5** on land
or tropical cyclones/hurricanes rated **C0–C5** over water. Includes a layered wind system
(global wind, gusts, storm events), grabbable flying blocks, sensor/siren/forecast blocks,
volcanoes (overworld only), and an in-game config GUI.

Requirements
------------
- Minecraft **1.7.10**, Forge **10.13.0.1180** or newer (1.7.10 family)
- Java 7/8 (ForgeGradle 1.2 era toolchain; modern JDKs cannot run this build)
- CoroUtil is **embedded** in this mod since v2 (see below) — no separate CoroUtil jar needed

Building
--------
CoroUtil sources are embedded (see next section), so a single build produces the complete jar.
No Gradle wrapper is included; use a Gradle 2.x compatible with ForgeGradle 1.2 and JDK 8:

```
gradle setupCIWorkspace build
```

Usage
-----
- In-game config GUI: pause menu button **"Weather2 Config"**, or type `/weather2 config` in chat.
  Settings are synced to the server; applying server settings requires OP (or singleplayer).
- Commands (OP):
  - `/weather2 storm create <rain|thunder|wind|spout|hail|F0|F1|F2|F3|F4|F5|C0|C1|C2|C3|C4|C5|hurricane> [alwaysProgress]`
  - `/weather2 storm killall`
  - `/weather2 volcano create` (overworld only)
- Storm/volcano state persists in `<world>/weather2/WeatherData_<dim>.dat` (with `_BACKUP0/_BACKUP1` copies).
- API for other mods: `weather2.api.WindReader` (wind angle/speed per dimension — note the
  `parLocation` argument is currently ignored, wind is simulated per-dimension), plus IMC
  messages `weather.storms`, `weather.lightning`, `weather.wind` sent by the server.

Embedded CoroUtil
-----------------
Since v2 the sources of [CoroUtil](https://github.com/Corosauce/CoroUtil/tree/master)
(the 1.7.10 line: branch `master` @ `1c98e58`, v1.1.4) are vendored into this repository
under `src/main/java` (packages `CoroUtil`, `extendedrenderer`, `modconfig`, `CoroPets`,
`build`) together with its `assets/*` resources, and `mcmod.info` carries both the
`weather2` and `coroutil` entries. Rationale: ForgeGradle compiles and reobfuscates
everything in one pass, so the shipped jar contains SRG-named classes throughout —
merging a prebuilt CoroUtil jar instead would mix deobfuscated names in and break at runtime.

Notes:
- The embedded code registers the same nested mods as a standalone CoroUtil install
  (`CoroAI`, `ExtendedRenderer`, `ConfigMod`, `CoroPets`, `BuildMod`). If you also have a
  standalone CoroUtil jar in `mods/`, remove it to avoid duplicate registrations.
- Other Corosauce mods that look for CoroUtil should find the embedded copy in this jar.
- Updates to CoroUtil: re-copy the pinned upstream tree over the vendored packages
  and re-test; do not edit vendored files casually (keep them diffable against upstream).

Status / license
----------------
This fork uses simple sequential release versions: **v1** (first release, based on the historical snapshot v2.3.20 from December 2017), **v2** (CoroUtil embedded, single self-contained jar — one artifact, one version number for the mod and its embedded library) and **v3** (shelter fix: sealed glass/solid rooms now block tornado pull), **v4** (tornadoes no longer tear up/damage blocks by default — `Storm_Tornado_grabBlocks` defaults to off) and **v5** (tornadoes scuff the ground along their path: surface grass blocks turn to dirt like sheep grazing, `Storm_Tornado_TurnGrassToDirt`) and **v6** (weather save no longer aborted when the filesystem refuses fsync — fixes repeated `SyncFailedException` spam and stale weather data on such servers) and **v7** (tornadoes rip out and scatter loose plants — the owner-named ones only: vanilla tallgrass:1 and, with Biomes O' Plenty installed, foliage:1 and lilyBop:0/2 — while terrain stays protected) and **v8** (plant list narrowed to exactly the owner-named blocks; the fern mistakenly included in v7 removed) and **v9** (more owner-named plants added to the scatter list — yellow/red flowers, brown mushroom, cobweb, BOP flowers:0/4, foliage:10, HarvestCraft gardens — plus Russian localization of the EZ config GUI, pause-menu button and advanced-settings descriptions) and **v10** (complete mcmod.info for all embedded mods so the mod list shows full info instead of 'no info found', en/ru lang files for block names, and the Weather Forecast station labels in Russian) and **v11** (display name is now Weather Storms Tornadoes everywhere — mod list, block tooltips, creative tab; mcmod.info simplified to a single rich entry for the main mod with repository URL, tornado logo, Max_Haswell as author and original authors in credits) and **v12** (Weather Machine chat messages translated to Russian; its crafting recipe removed — the storm-forcing block is no longer survival-craftable, creative/admin only, anti-griefing) and **v13** (Weather Deflector gets its own recipe with a diamond core instead of a Weather Machine, so it is survival-craftable again) and **v14** (upgrade toward newer versions: Weather Forecast station shows estimated tornado spawn chance nearby; Weather Machine gains a firenado mode (creative/admin only); tornado funnel spins faster by default; strong wind shoves the player and kicks up ground dust - both toggleable in config) and **v15** (firenado fire is temporary: every fire block the firenado starts is tracked and extinguishes itself after a configurable lifetime, default 10 seconds, so it cannot burn forever) and **v16** (named hurricanes shown on the forecast station, optional EF6 stage via config Storm_Tornado_MaxStage=6, funnel tinted by the surface block under it, entity grab blacklist config, optional storm lifetime limit config, and squidnadoes over water) and **v17** (/weather2 command replies in Russian and operator-only, forecast station shows closest storm type/distance again, stage cap extended to F10 as a joke, and a craftable handheld Tornado Sensor item reporting nearest storm direction/distance/severity) and **v18** (backports from the official 1.12.2 branch audit: moving-block spawn/NBT null-tile guards (#258), forecast station race-condition null guard, and opt-in tornado grabbing of dropped items, off by default like upstream) and **v19** (crash-hardening audit: null-manager guards for siren/wind/render/packet paths, and every config-driven `nextInt` guarded against 0/negative values so bad config values can no longer crash the server) and **v20** (fixed: tornadoes no longer suck players in when a solid ceiling/roof is directly above them — under blocks or in a sealed house with a high ceiling the overhead pull is now blocked). Releases are built automatically by GitHub Actions (`.github/workflows/release.yml`) on tag push with JDK 8 + Gradle 2.7 + ForgeGradle 1.2 and published as GitHub releases.
No license file is included in this repository — all rights remain with the original author
(Corosus / Corosauce), including the embedded CoroUtil sources. See `ANALYSIS.md` for a full
code analysis and a list of fixes applied to this snapshot (NPE in dimension deregistration,
snapshot iteration fixes, atomic saves, client-thread safety, command guards).
