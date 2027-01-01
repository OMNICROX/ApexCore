# Apex Core

[![Discord](https://img.shields.io/badge/Discord-Nation%20of%20Awesome-5865F2?logo=discord&logoColor=white)](https://discord.gg/a8VRt3jmuT)

The [Apex Ascension](https://www.curseforge.com/minecraft/modpacks/apex-ascension) modpack's own recipe changes, fixes
and integrations as a mod (Minecraft 1.20.1, Forge), the way GT New Horizons has NewHorizonsCoreMod. It replaces the
pack's KubeJS scripts one at a time. It is made for that pack; other packs will mostly want
[GregTech Apex Additions](https://github.com/OMNICROX/GregTech-Apex-Additions) instead.

## What it does so far

| Was the KubeJS script | Now | Notes |
| --- | --- | --- |
| `apex_purified_water.js` | `recipe.WaferRecipes` | Purified water grades in high-tier wafer recipes; also fixes the GTCA wafer bug. Delete the script when installing Apex Core. |
| (new in 0.2.0 - 0.3.1) | `recipe.Ae2ProcessorRecipes` | Applied Energistics 2 without the Inscriber, as in GT New Horizons. Forming Press: plate + inscriber press (kept) makes the printed part, a press + iron block copies a press. Assembler: printed circuit + printed silicon + molten redstone makes the processor. Macerator: the dusts. Covers Advanced AE, MEGA Cells, InsaneAE, Applied Flux and Extended Terminal / Myotus; all Inscriber and Circuit Cutter recipes and the Reaction Chamber's processor recipes are removed. Only with AE2 installed; config `ae2.replaceInscriber` and `ae2.processorsInGregTechMachines`. |

The pack's title screen is here too (`client.title`), with a Continue button for the last world and a column for the buttons other
mods add. What it looks like is for you to find out. Players can switch back to the normal Minecraft menu on the screen itself
or in `apexcore-client.toml`.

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
GPL-3.0-or-later, see [LICENSE](LICENSE), with additional terms under GPL section 7 (keep the credits, give a modified
version its own name and mod ID, don't use our names to promote it): [ADDITIONAL-TERMS.md](ADDITIONAL-TERMS.md).

## Community
Questions, bug reports, suggestions and the Apex Ascension server all live on the Discord: [join here](https://discord.gg/a8VRt3jmuT).
Bug reports are also welcome as GitHub issues.

## The Apex mods

| Mod | Job |
| --- | --- |
| [Apex Lib](https://github.com/OMNICROX/ApexLib) | Shared code for the mods below. Does nothing on its own. |
| [GregTech Apex Additions](https://github.com/OMNICROX/GregTech-Apex-Additions) | GregTech content: machines, materials, GTNH-style multiblocks. |
| [Apex Core](https://github.com/OMNICROX/ApexCore) | The pack's own recipe changes and integrations, moved out of KubeJS. |
| [Apex Guide](https://github.com/OMNICROX/ApexGuide) | The in-game guidebook. |
| [RE:Architecture Craft](https://github.com/OMNICROX/RE-Architecture-Craft) | ArchitectureCraft, rebuilt: Sawbench shapes for building (Forge, NeoForge, Fabric). |
