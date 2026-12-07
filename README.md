# Apex Core

The [Apex Ascension](https://www.curseforge.com/minecraft/modpacks/apex-ascension) modpack's own recipe changes, fixes
and integrations as a mod (Minecraft 1.20.1, Forge), the way GT New Horizons has NewHorizonsCoreMod. It replaces the
pack's KubeJS scripts one at a time. It is made for that pack; other packs will mostly want
[GregTech Apex Additions](https://github.com/OMNICROX/GregTech-Apex-Additions) instead.

## What it does so far

| Was the KubeJS script | Now | Notes |
| --- | --- | --- |
| `apex_purified_water.js` | `recipe.WaferRecipes` | Purified water grades in high-tier wafer recipes; also fixes the GTCA wafer bug. Delete the script when installing Apex Core. |

## Requirements
- Minecraft 1.20.1, Forge 47+
- GregTech CEu Modern 7.5.3+
- [Apex Lib](https://github.com/OMNICROX/ApexLib) 0.1.0+

## Building
```
./gradlew build
```
Needs JDK 17. The jar ends up in `build/libs`. Apex Lib is downloaded from its GitHub release (version in
`gradle.properties`); to build against a local jar instead, put it in `libs/` under its release name.

## Versions
`main.update.bugfix`: 1.0.0 is a main release, 1.1.0 an update with new features, 1.1.1 bug fixes only. Versions
below 1.0.0 are betas. Every version is a [release](../../releases) with its jar and its changes; all changes are
also in [CHANGELOG.md](CHANGELOG.md).

## License
GPL-3.0-or-later, see [LICENSE](LICENSE).

## The Apex mods

| Mod | Job |
| --- | --- |
| [Apex Lib](https://github.com/OMNICROX/ApexLib) | Shared code for the mods below. Does nothing on its own. |
| [GregTech Apex Additions](https://github.com/OMNICROX/GregTech-Apex-Additions) | GregTech content: machines, materials, GTNH-style multiblocks, the Ascension Gate. |
| [Apex Core](https://github.com/OMNICROX/ApexCore) | The pack's own recipe changes and integrations, moved out of KubeJS. |
| [Apex Guide](https://github.com/OMNICROX/ApexGuide) | The in-game guidebook. |
| [GTNH ArchitectureCraft Shapes](https://github.com/OMNICROX/GTNH-Architecture-Shapes) | Sawbench shapes for building. |
