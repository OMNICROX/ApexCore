package com.omnicrox.apexcore;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ApexCoreConfig {

    private ApexCoreConfig() {}

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue AE2_PROCESSORS_IN_GT_MACHINES;
    public static final ForgeConfigSpec.BooleanValue AE2_REPLACE_INSCRIBER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("ae2");
        AE2_PROCESSORS_IN_GT_MACHINES = b
                .comment("Applied Energistics 2 processors can be made in GregTech machines: printed parts in the Forming Press",
                        "(the inscriber press is not used up), processors in the Assembler.")
                .define("processorsInGregTechMachines", true);
        AE2_REPLACE_INSCRIBER = b
                .comment("Removes every Inscriber recipe, whichever mod adds it, and the crafting recipes for the Inscriber and Extended",
                        "Inscriber. What AE2, Advanced AE, MEGA Cells, InsaneAE, Applied Flux and Extended Terminal / Myotus made in it",
                        "moves to the Forming Press, Assembler and Macerator. Needs processorsInGregTechMachines.",
                        "Also removes ExtendedAE's Circuit Cutter (its recipes and the block's recipe) and the Advanced AE Reaction",
                        "Chamber's recipes that make finished processors; the Reaction Chamber itself stays.",
                        "Changes apply on the next start or /reload.")
                .define("replaceInscriber", true);
        b.pop();
        SPEC = b.build();
    }

    /** config values are read while recipes load, which on a dedicated server can be before the file is loaded */
    static boolean get(ForgeConfigSpec.BooleanValue value) {
        try {
            return value.get();
        } catch (IllegalStateException notLoadedYet) {
            return value.getDefault();
        }
    }

    public static boolean ae2Processors() {
        return get(AE2_PROCESSORS_IN_GT_MACHINES);
    }

    public static boolean replaceInscriber() {
        return ae2Processors() && get(AE2_REPLACE_INSCRIBER);
    }
}
