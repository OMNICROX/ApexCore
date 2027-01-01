package com.omnicrox.apexcore.client.title;

import com.omnicrox.apexcore.ApexCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Puts {@link ApexTitleScreen} where Minecraft would open its own title screen, unless the player switched it off. */
@Mod.EventBusSubscriber(modid = ApexCore.MOD_ID, value = Dist.CLIENT)
final class TitleScreenEvents {

    /** picked just now; null = as in the config */
    @Nullable
    private static TitleConfig.Style picked;

    private TitleScreenEvents() {}

    /**
     * Saves the choice and shows it. The config isn't asked again for that: right after a save Forge's file watcher can
     * still put the old value back for a moment.
     */
    static void choose(TitleConfig.Style style) {
        save(style);
        picked = style;
        try {
            Minecraft.getInstance().setScreen(new TitleScreen());
        } finally {
            picked = null;
        }
    }

    private static void save(TitleConfig.Style style) {
        TitleConfig.STYLE.set(style);
        TitleConfig.STYLE.save();
    }

    /** Last: the Aether's Menu List replaces every title screen with the one picked there, and ours has to come after that. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void opening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof TitleScreen) || Minecraft.getInstance().isDemo()) return;
        Screen asked = event.getScreen();
        TitleLook look = (picked == null ? TitleConfig.STYLE.get() : picked).look();
        if (look == null) {
            if (event.getNewScreen() instanceof ApexTitleScreen) event.setNewScreen(new TitleScreen());
        } else if (asked instanceof ApexTitleScreen) {
            event.setNewScreen(asked);                             // back from the options, for example
        } else if (asked.getClass() == TitleScreen.class && !fromMenuList(event.getCurrentScreen())) {
            event.setNewScreen(new ApexTitleScreen(look));
        } else {
            save(TitleConfig.Style.MINECRAFT);                     // the player picked another mod's title screen, so that one stays
        }
    }

    private static boolean fromMenuList(@Nullable Screen screen) {
        return screen != null && screen.getClass().getName().startsWith("com.aetherteam.cumulus.");
    }

    /** Last, so that the buttons other mods add are already there. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void afterInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof ApexTitleScreen screen) {
            screen.placeForeignButtons();
        } else if (event.getScreen() instanceof TitleScreen title && !Minecraft.getInstance().isDemo()) {
            // the way back, one above the other next to the buttons, where no other mod has put anything
            int keys = TitleConfig.Style.values().length - 1, x = title.width / 2 + 104, y = title.height / 4 + 115 - 18 * keys;
            while (x + 48 < title.width && taken(title, x, y, 24, 18 * keys)) x += 4;
            for (TitleConfig.Style style : TitleConfig.Style.values()) {
                if (style.look() == null) continue;
                event.addListener(new SteelButton.StyleKey(null, x, y, style));
                y += 18;
            }
        }
    }

    private static boolean taken(Screen screen, int x, int y, int w, int h) {
        return screen.children().stream().anyMatch(child -> child instanceof AbstractWidget widget
                && widget.getX() < x + w && widget.getX() + widget.getWidth() > x && widget.getY() < y + h && widget.getY() + widget.getHeight() > y);
    }
}
