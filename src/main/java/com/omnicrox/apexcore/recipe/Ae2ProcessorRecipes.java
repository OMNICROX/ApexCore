package com.omnicrox.apexcore.recipe;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.omnicrox.apexcore.ApexCore;
import com.omnicrox.apexcore.ApexCoreConfig;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.FORMING_PRESS_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MACERATOR_RECIPES;

/**
 * Applied Energistics 2 processors in GregTech machines, the way GT New Horizons does it (GT5-Unofficial's
 * FormingPressRecipes and AssemblerRecipes): a plate and the inscriber press, which is not used up, make the printed
 * part in a Forming Press; a printed circuit, a printed silicon and one ingot of molten redstone make the processor in
 * an Assembler.
 * <p>
 * With {@code ae2.replaceInscriber} (default on) the Inscriber goes away completely: all of its recipes, whichever mod adds them, are removed
 * after every recipe load, together with ExtendedAE's Circuit Cutter recipes and the Advanced AE Reaction Chamber's
 * processor recipes (the other ways to make processors without GregTech), and what they made moves to the Forming Press (printed parts, press copies, combined
 * presses), the Assembler (processors) and the Macerator (dusts).
 */
public final class Ae2ProcessorRecipes {

    private Ae2ProcessorRecipes() {}

    private static final String ID = ApexCore.MOD_ID + ":ae2/";

    private static final ResourceLocation INSCRIBER_TYPE = new ResourceLocation("ae2", "inscriber");
    /** ExtendedAE's Circuit Cutter cuts printed parts straight out of blocks: a way around the Forming Press */
    private static final ResourceLocation CUTTER_TYPE = new ResourceLocation("expatternprovider", "circuit_cutter");
    /** Advanced AE's Reaction Chamber stays, without its recipes that make finished processors */
    private static final Set<ResourceLocation> REACTION_PROCESSORS = Set.of(
            new ResourceLocation("advanced_ae", "logic_processor_chamber"),
            new ResourceLocation("advanced_ae", "calculation_processor_chamber"),
            new ResourceLocation("advanced_ae", "engineering_processor_chamber"),
            new ResourceLocation("advanced_ae", "quantum_processor_chamber"),
            new ResourceLocation("advanced_ae", "accumulation_processor_chamber"),
            new ResourceLocation("advanced_ae", "energy_processor_chamber"),
            new ResourceLocation("myotus", "advanced_ae/reaction_chamer/aae_compat_processor"),
            new ResourceLocation("insaneae", "compat/advanced_ae/reaction/insane_processor"));
    /** the blocks that only run the removed recipes */
    private static final Set<ResourceLocation> INSCRIBER_BLOCKS = Set.of(new ResourceLocation("ae2", "inscriber"),
            new ResourceLocation("expatternprovider", "ex_inscriber"),
            new ResourceLocation("expatternprovider", "circuit_cutter"),
            new ResourceLocation("extendedae_plus", "circuit_cutter_plus"));

    private static boolean active() {
        return ModList.get().isLoaded("ae2") && ApexCoreConfig.ae2Processors();
    }

    private static boolean replacing() {
        return ModList.get().isLoaded("ae2") && ApexCoreConfig.replaceInscriber();
    }

    private static boolean inscriberRecipe(Recipe<?> r) {
        ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(r.getType());
        if (INSCRIBER_TYPE.equals(type) || CUTTER_TYPE.equals(type)) return true;
        if (REACTION_PROCESSORS.contains(r.getId())) return true;
        // Advanced AE doesn't register the type of its Reaction Chamber, so other add-ons' recipes for it are known by their class
        if (type == null ? r.getClass().getName().contains("ReactionChamber")
                : type.getNamespace().equals("advanced_ae") && type.getPath().contains("reaction")) return makesProcessor(r);
        // crafting recipes for the Inscriber itself. Custom recipe types can need a level or a container for their
        // result, so only vanilla crafting is looked at; a pack that moves AE2 crafting elsewhere removes its own.
        if (r.getType() != RecipeType.CRAFTING) return false;
        try {
            ItemStack out = r.getResultItem(RegistryAccess.EMPTY);
            return !out.isEmpty() && INSCRIBER_BLOCKS.contains(BuiltInRegistries.ITEM.getKey(out.getItem()));
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** a Reaction Chamber recipe from another add-on that makes a processor ("..._processor", not a printed part) */
    private static boolean makesProcessor(Recipe<?> r) {
        try {
            ItemStack out = r.getResultItem(RegistryAccess.EMPTY);
            if (out == null || out.isEmpty()) return false;
            String path = BuiltInRegistries.ITEM.getKey(out.getItem()).getPath();
            return path.endsWith("_processor") && !path.startsWith("printed_");
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Takes every Inscriber and Circuit Cutter recipe and the Reaction Chamber's processor recipes out of the recipe manager after a (re)load, whichever mod or data pack added it.
     * GTCEu's own recipe removal can't do this: it only reaches recipes in packs below GTCEu's, which mod jars are not.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void strip(RecipeManager manager) {
        if (!replacing()) return;
        try {
            int removed = 0;
            Map<String, Integer> byKind = new java.util.TreeMap<>();
            for (Field f : RecipeManager.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !Map.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Map<Object, Object> map = (Map<Object, Object>) f.get(manager);
                if (map == null || map.isEmpty()) continue;
                Object firstValue = map.values().iterator().next();
                if (firstValue instanceof Map) { // recipes: type -> (id -> recipe)
                    ImmutableMap.Builder<Object, Object> byType = ImmutableMap.builder();
                    for (Map.Entry<Object, Object> e : map.entrySet()) {
                        ImmutableMap.Builder<Object, Object> kept = ImmutableMap.builder();
                        for (Map.Entry<Object, Object> r : ((Map<Object, Object>) e.getValue()).entrySet()) {
                            if (inscriberRecipe((Recipe<?>) r.getValue())) {
                                removed++;
                                ResourceLocation kind = BuiltInRegistries.RECIPE_TYPE.getKey(((Recipe<?>) r.getValue()).getType());
                                // Advanced AE doesn't register its Reaction Chamber recipe type
                                byKind.merge(kind == null ? "reaction chamber" : kind.toString(), 1, Integer::sum);
                            }
                            else kept.put(r);
                        }
                        byType.put(e.getKey(), kept.build());
                    }
                    f.set(manager, byType.build());
                } else if (firstValue instanceof Recipe) { // byName: id -> recipe
                    ImmutableMap.Builder<Object, Object> kept = ImmutableMap.builder();
                    for (Map.Entry<Object, Object> r : map.entrySet())
                        if (!inscriberRecipe((Recipe<?>) r.getValue())) kept.put(r);
                    f.set(manager, kept.build());
                }
            }
            ApexCore.LOGGER.info("[ApexCore] Inscriber replaced: removed {} recipes (Inscriber, Circuit Cutter, Reaction Chamber processors) {}", removed, byKind);
        } catch (ReflectiveOperationException | RuntimeException e) {
            ApexCore.LOGGER.error("[ApexCore] could not remove the Inscriber recipes", e);
        }
    }

    private static Item item(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null || item == Items.AIR ? null : item;
    }

    private static boolean has(Item... items) {
        for (Item i : items) if (i == null) return false;
        return true;
    }

    public static void add(Consumer<FinishedRecipe> provider) {
        if (!active()) return;
        boolean all = replacing();
        Item silicon = item("ae2:printed_silicon");

        // AE2: plates as in GT New Horizons
        printed(provider, "silicon", item("ae2:silicon_press"), plate, GTMaterials.Silicon, silicon, LV);
        for (Object[] p : new Object[][] { { "calculation", GTMaterials.CertusQuartz }, { "engineering", GTMaterials.Diamond },
                { "logic", GTMaterials.Gold } }) {
            String name = (String) p[0];
            Item print = item("ae2:printed_" + name + "_processor");
            printed(provider, name + "_processor", item("ae2:" + name + "_processor_press"), plate, (Material) p[1], print, LV);
            processor(provider, name, print, silicon, null, item("ae2:" + name + "_processor"), LV);
        }
        if (!all) return;

        // the add-ons' processors keep their own ingredients
        Item quantumPress = item("advanced_ae:quantum_processor_press"), quantumPrint = item("advanced_ae:printed_quantum_processor");
        printed(provider, "quantum_processor", quantumPress, item("advanced_ae:quantum_alloy"), quantumPrint, IV);
        processor(provider, "quantum", quantumPrint, silicon, null, item("advanced_ae:quantum_processor"), IV);

        Item compatPress = item("myotus:compat_press"), compatPrint = item("myotus:printed_compat_processor");
        printed(provider, "compat_processor", compatPress, item("myotus:charged_ender_pearl"), compatPrint, HV);
        processor(provider, "compat", compatPrint, silicon, null, item("myotus:compat_processor"), HV);

        Item energyPress = item("appflux:energy_processor_press"), energyPrint = item("appflux:printed_energy_processor");
        printed(provider, "energy_processor", energyPress, item("appflux:charged_redstone"), energyPrint, HV);
        processor(provider, "energy", energyPrint, silicon, null, item("appflux:energy_processor"), HV);

        Item accPress = item("megacells:accumulation_processor_press"), accPrint = item("megacells:printed_accumulation_processor");
        Item acc = item("megacells:accumulation_processor");
        printed(provider, "accumulation_processor", accPress, item("megacells:sky_steel_ingot"), accPrint, ZPM);
        processor(provider, "accumulation", accPrint, silicon, item("ae2:fluix_dust"), acc, ZPM);

        Item insanePress = item("insaneae:insane_processor_press"), insanePrint = item("insaneae:printed_insane_processor");
        printed(provider, "insane_processor", insanePress, item("ae2:singularity"), insanePrint, UV);
        processor(provider, "insane", insanePrint, silicon, acc, item("insaneae:insane_processor"), UV);

        // a press and a block of iron make a second press
        for (String name : List.of("silicon", "calculation_processor", "engineering_processor", "logic_processor"))
            copy(provider, name, item("ae2:" + name + "_press"), LV);
        copy(provider, "quantum_processor", quantumPress, IV);
        copy(provider, "energy_processor", energyPress, HV);
        copy(provider, "accumulation_processor", accPress, ZPM);
        copy(provider, "insane_processor", insanePress, UV);

        // presses made out of two other presses (both are used up, as in the Inscriber)
        Item calc = item("ae2:calculation_processor_press"), eng = item("ae2:engineering_processor_press"),
                logic = item("ae2:logic_processor_press");
        combine(provider, "quantum_processor", eng, item("advanced_ae:shattered_singularity"), logic, quantumPress, IV);
        combine(provider, "accumulation_processor", calc, item("ae2:singularity"), eng, accPress, ZPM);
        combine(provider, "insane_processor", accPress, item("ae2:quantum_entangled_singularity"), logic, insanePress, UV);

        // dusts. Certus quartz and ender pearls already have GregTech macerator recipes; their dusts convert by hand
        // because a few recipes ask for AE2's own dust item.
        macerate(provider, "fluix_dust", item("ae2:fluix_crystal"), item("ae2:fluix_dust"));
        macerate(provider, "sky_dust", item("ae2:sky_stone_block"), item("ae2:sky_dust"));
        macerate(provider, "sky_dust_from_ad_astra", item("ad_astra:sky_stone"), item("ae2:sky_dust"));
        macerate(provider, "quantum_infused_dust", item("advanced_ae:shattered_singularity"), item("advanced_ae:quantum_infused_dust"));
        convert(provider, "certus_quartz_dust", GTMaterials.CertusQuartz, item("ae2:certus_quartz_dust"));
        convert(provider, "ender_dust", GTMaterials.EnderPearl, item("ae2:ender_dust"));
    }

    private static void printed(Consumer<FinishedRecipe> provider, String name, Item press,
                                com.gregtechceu.gtceu.api.data.tag.TagPrefix prefix, Material material, Item out, int tier) {
        if (!has(press, out)) return;
        FORMING_PRESS_RECIPES.recipeBuilder(ID + "printed_" + name)
                .inputItems(prefix, material)
                .notConsumable(press)
                .outputItems(out)
                .duration(200).EUt(VA[tier] / 2).save(provider);
    }

    private static void printed(Consumer<FinishedRecipe> provider, String name, Item press, Item input, Item out, int tier) {
        if (!has(press, input, out)) return;
        FORMING_PRESS_RECIPES.recipeBuilder(ID + "printed_" + name)
                .inputItems(input)
                .notConsumable(press)
                .outputItems(out)
                .duration(200).EUt(VA[tier] / 2).save(provider);
    }

    /** printed circuit + printed silicon + molten redstone, or + {@code third} where the Inscriber used something else */
    private static void processor(Consumer<FinishedRecipe> provider, String name, Item print, Item silicon, Item third,
                                  Item out, int tier) {
        if (!has(print, silicon, out)) return;
        var b = ASSEMBLER_RECIPES.recipeBuilder(ID + name + "_processor")
                .inputItems(print)
                .inputItems(silicon);
        if (third != null) b.inputItems(third);
        else b.inputFluids(GTMaterials.Redstone.getFluid(L));
        b.outputItems(out).duration(64).EUt(VA[tier]).save(provider);
    }

    private static void copy(Consumer<FinishedRecipe> provider, String name, Item press, int tier) {
        if (press == null) return;
        FORMING_PRESS_RECIPES.recipeBuilder(ID + "copy_" + name + "_press")
                .inputItems(Items.IRON_BLOCK)
                .notConsumable(press)
                .outputItems(press)
                .duration(200).EUt(VA[tier] / 2).save(provider);
    }

    private static void combine(Consumer<FinishedRecipe> provider, String name, Item top, Item middle, Item bottom,
                                Item out, int tier) {
        if (!has(top, middle, bottom, out)) return;
        FORMING_PRESS_RECIPES.recipeBuilder(ID + name + "_press")
                .inputItems(top)
                .inputItems(middle)
                .inputItems(bottom)
                .outputItems(out)
                .duration(200).EUt(VA[tier]).save(provider);
    }

    private static void macerate(Consumer<FinishedRecipe> provider, String name, Item in, Item out) {
        if (!has(in, out)) return;
        MACERATOR_RECIPES.recipeBuilder(ID + name)
                .inputItems(in)
                .outputItems(out)
                .duration(40).EUt(2).save(provider);
    }

    private static void convert(Consumer<FinishedRecipe> provider, String name, Material material, Item out) {
        if (out == null) return;
        VanillaRecipeHelper.addShapelessRecipe(provider, new ResourceLocation(ApexCore.MOD_ID, "ae2/" + name),
                new ItemStack(out), new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(dust, material));
    }

    /** an Inscriber recipe from a mod or script this class doesn't know would be a way around the GregTech machines */
    public static void reportLeftovers(MinecraftServer server) {
        if (!replacing()) return;
        List<ResourceLocation> left = server.getRecipeManager().getRecipes().stream()
                .filter(Ae2ProcessorRecipes::inscriberRecipe)
                .map(r -> r.getId()).sorted().toList();
        if (left.isEmpty()) ApexCore.LOGGER.info("[ApexCore] Inscriber replaced: no Inscriber recipes left after start");
        else
            ApexCore.LOGGER.warn("[ApexCore] {} Inscriber / Circuit Cutter / Reaction Chamber processor recipes are still there (not removed by ae2.replaceInscriber): {}",
                    left.size(), left);
    }
}
