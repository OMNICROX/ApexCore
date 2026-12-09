# Changelog

Versions are `main.update.bugfix`. Newest first.

## 0.3.1
- `ae2.replaceInscriber` now also closes the other two ways to make processors without GregTech:
  - ExtendedAE's Circuit Cutter is removed: its recipes and the crafting recipes for it and ExtendedAE Plus's version.
  - The Advanced AE Reaction Chamber loses its recipes that make finished processors. The chamber and its other
    recipes stay.

## 0.3.0
- The Applied Energistics 2 Inscriber is replaced by GregTech machines (config `ae2.replaceInscriber`, on by default):
  - Every Inscriber recipe is removed, whichever mod adds it, along with the crafting recipes for the Inscriber and
    ExtendedAE's Extended Inscriber.
  - Forming Press: printed parts for the add-on processors too (Advanced AE quantum, MEGA Cells accumulation, InsaneAE
    insane, Applied Flux energy, Extended Terminal / Myotus compat) with their original ingredients; a press + a block
    of iron makes a second press; the combined presses (quantum, accumulation, insane).
  - Assembler: the add-on processors.
  - Macerator: fluix dust, sky stone dust, quantum infused dust. GregTech's certus quartz and ender pearl dust convert
    to AE2's by hand.
  - Add-on recipes run at HV (compat, energy), IV (quantum), ZPM (accumulation) and UV (insane).
- New config file `apexcore-common.toml`; `ae2.processorsInGregTechMachines` turns the 0.2.0 recipes off.

## 0.2.0
- Applied Energistics 2 processors can be made in GregTech machines, as in GT New Horizons, so the large Forming Press
  and Assembler multiblocks can mass-produce them:
  - Forming Press: certus quartz, diamond, gold or silicon plate + the matching inscriber press (not used up) makes
    the printed calculation, engineering or logic circuit or printed silicon (10 s, 16 EU/t).
  - Assembler: printed circuit + printed silicon + 144 mB molten redstone makes the processor (3.2 s, 30 EU/t).
  - Only with AE2 installed. AE2's Inscriber recipes are unchanged.

## 0.1.0
First public version.
- Wafer recipes use purified water grades (was the KubeJS script `apex_purified_water.js`); fixes the GTCA wafer bug.
