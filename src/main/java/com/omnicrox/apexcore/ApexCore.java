package com.omnicrox.apexcore;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.mojang.logging.LogUtils;
import com.omnicrox.apexcore.client.title.TitleConfig;
import com.omnicrox.apexcore.recipe.Ae2ProcessorRecipes;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Apex Core: the Apex Ascension pack's own changes (like GTNH's NewHorizonsCoreMod). Each KubeJS script that moves
 * here becomes a class under {@code recipe/} (or {@code worldgen/}, {@code integration/}) and the script is deleted.
 */
@Mod(ApexCore.MOD_ID)
public final class ApexCore {

    public static final String MOD_ID = "apexcore";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final GTRegistrate REGISTRATE = GTRegistrate.create(MOD_ID);

    public ApexCore() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ApexCoreConfig.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, TitleConfig.SPEC);
        // Dark Mode Everywhere darkens every picture a screen draws; the title screen's are meant to be as they are
        FMLJavaModLoadingContext.get().getModEventBus().addListener((InterModEnqueueEvent e) ->
                InterModComms.sendTo("darkmodeeverywhere", "dme-shaderblacklist", () -> "com.omnicrox.apexcore.client.title."));
        // runs after the recipe manager's own reload listener, so the recipes are loaded by then
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new SimplePreparableReloadListener<Void>() {

            @Override
            protected Void prepare(ResourceManager manager, ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(Void nothing, ResourceManager manager, ProfilerFiller profiler) {
                Ae2ProcessorRecipes.strip(e.getServerResources().getRecipeManager());
            }
        }));
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> Ae2ProcessorRecipes.reportLeftovers(e.getServer()));
        LOGGER.info("Apex Core loaded");
    }
}
