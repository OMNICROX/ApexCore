package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * What is behind the menu: a 640 x 360 pixel picture that always fills the window, and the parts of it that move.
 * Most moving layers are the same picture with one thing changed (lights out, eyes shut), faded in and out over it, so the
 * glow around that thing changes along with it.
 */
abstract class TitleScene {

    static final int W = 640, H = 360;

    private final ResourceLocation still;
    private final float anchorX, anchorY;

    /** @param anchorX where to cut when the window has another shape: 0 keeps the left edge, 1 the right one (y: top, bottom) */
    TitleScene(ResourceLocation still, float anchorX, float anchorY) {
        this.still = still;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    final void render(GuiGraphics g, long millis, boolean moving) {
        Window window = Minecraft.getInstance().getWindow();
        float width = window.getWidth(), height = window.getHeight(), scale = Math.max(width / W, height / H);
        g.pose().pushPose();
        // window pixels instead of GUI pixels, so the picture stays sharp at every GUI scale
        float gui = (float) (1 / window.getGuiScale());
        g.pose().scale(gui, gui, 1);
        g.pose().translate(Math.round((width - W * scale) * anchorX), Math.round((height - H * scale) * anchorY), 0);
        g.pose().scale(scale, scale, 1);
        RenderSystem.disableBlend();
        layer(g, still, 1, 0, 0, W, H);
        RenderSystem.enableBlend();
        parts(g, moving ? millis : 0, moving);
        g.setColor(1, 1, 1, 1);
        g.pose().popPose();
    }

    /** Draws the moving parts; with {@code moving} off only those the picture isn't complete without. */
    protected abstract void parts(GuiGraphics g, long millis, boolean moving);

    /** 0 to 1 and back, once every {@code period} seconds */
    static float wave(double seconds, double period, double offset) {
        return (float) (.5 - .5 * Math.cos((seconds / period + offset * .37) * Math.PI * 2));
    }

    /** now and then twice in a row */
    static boolean eyesShut(double seconds) {
        double eyes = seconds % 7.3;
        return eyes < .16 || eyes > .38 && eyes < .52 && (int) (seconds / 7.3) % 3 == 0;
    }

    static void layer(GuiGraphics g, ResourceLocation texture, float alpha, int x, int y, int w, int h) {
        if (alpha < .01F) return;
        g.setColor(1, 1, 1, alpha);
        g.blit(texture, x, y, x, y, w, h, W, H);
    }
}
