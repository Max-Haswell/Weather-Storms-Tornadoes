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
- [CoroUtil](https://github.com/Corosauce/CoroUtil) — the author's companion library, required at compile time and runtime

Building
--------
CoroUtil is a separate project and is not vendored in this repository. Build it first, then
point `coroutilDir` at its compiled classes (or a jar built from it):

```
git clone <CoroUtil repo> ../forge-1.7.10-CoroUtil   # default expected sibling layout, or use -PcoroutilDir=
gradle build                                          # no Gradle wrapper is included; use a Gradle 2.x compatible with ForgeGradle 1.2
# or: gradle build -PcoroutilDir=/path/to/CoroUtil/build/classes/main/
```

The default sibling layout (`../forge-1.7.10-CoroUtil/build/classes/main/`) matches the
original author's local setup; `-PcoroutilDir=...` overrides it for CI/other machines.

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

Status / license
----------------
This fork's first release is **v1** (based on the historical snapshot v2.3.20 from December 2017) for Minecraft 1.7.10. Releases are built automatically by GitHub Actions (`.github/workflows/release.yml`) on tag push: it builds CoroUtil (1.7.10 line, `Corosauce/CoroUtil@master`) and then this mod with JDK 8 + Gradle 2.7 + ForgeGradle 1.2, and publishes the jar as a GitHub release.
No license file is included in this repository — all rights remain with the original author
(Corosus / Corosauce). See `ANALYSIS.md` for a full code analysis and a list of fixes applied
to this snapshot (NPE in dimension deregistration, snapshot iteration fixes, atomic saves,
client-thread safety, command guards).
