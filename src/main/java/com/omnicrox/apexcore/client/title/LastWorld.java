package com.omnicrox.apexcore.client.title;

import com.omnicrox.apexcore.ApexCore;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelSummary;
import org.jetbrains.annotations.Nullable;

/** The world played last, for the "Continue" button. Read in the background: a big save folder takes a moment. */
final class LastWorld {

    private boolean known;
    @Nullable
    private LevelSummary world;

    void read(Runnable whenDone) {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            minecraft.getLevelSource().loadLevelSummaries(minecraft.getLevelSource().findLevelCandidates())
                    .exceptionally(error -> {
                        ApexCore.LOGGER.warn("Could not read the worlds for the title screen", error);
                        return List.of();
                    })
                    .thenAcceptAsync(worlds -> {
                        world = worlds.stream().max((a, b) -> Long.compare(a.getLastPlayed(), b.getLastPlayed())).orElse(null);
                        known = true;
                        whenDone.run();
                    }, minecraft);
        } catch (LevelStorageException e) {
            ApexCore.LOGGER.warn("Could not list the worlds for the title screen", e);
        }
    }

    boolean known() {
        return known;
    }

    boolean exists() {
        return world != null;
    }

    String name() {
        return world.getLevelName().isBlank() ? world.getLevelId() : world.getLevelName();
    }

    Component played() {
        long days = ChronoUnit.DAYS.between(Instant.ofEpochMilli(world.getLastPlayed()).atZone(ZoneId.systemDefault()).toLocalDate(), LocalDate.now());
        if (days <= 0) return Component.translatable("apexcore.title.played.today");
        if (days == 1) return Component.translatable("apexcore.title.played.yesterday");
        return Component.translatable("apexcore.title.played.days", days);
    }

    void open(Screen from) {
        Minecraft minecraft = Minecraft.getInstance();
        if (world == null) {
            CreateWorldScreen.openFresh(minecraft, from);
        } else if (world.isDisabled() || world instanceof LevelSummary.SymlinkLevelSummary || world.backupStatus().shouldBackup()
                || world.askToOpenWorld() || !minecraft.getLevelSource().levelExists(world.getLevelId())) {
            minecraft.setScreen(new SelectWorldScreen(from));      // Minecraft has a question about this one: ask it there
        } else {
            minecraft.forceSetScreen(new GenericDirtMessageScreen(Component.translatable("selectWorld.data_read")));
            minecraft.createWorldOpenFlows().loadLevel(from, world.getLevelId());
        }
    }
}
