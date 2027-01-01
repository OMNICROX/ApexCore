package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Foundry: a casting hall with Exo Foundries and Mega Blast Furnaces, and Maxwell on the crane. */
final class FoundryScene extends TitleScene {

    private static final ResourceLocation INGOTS = TitleLook.texture("foundry/ingots"), CONTAINER = TitleLook.texture("foundry/container"),
            COLUMNS = TitleLook.texture("foundry/columns"), FURNACES = TitleLook.texture("foundry/furnaces"),
            LAMP = TitleLook.texture("foundry/lamp"), BLINK = TitleLook.texture("foundry/blink");

    /** the sheet with the rolling ingots: every frame takes them a bit closer, the last one leads back to the first */
    private static final int FRAMES = 40, COLUMNS_IN_SHEET = 8, FRAME_W = 280, FRAME_H = 179, INGOTS_X = 287, INGOTS_Y = 181;
    private static final double SECONDS_PER_INGOT = 7;

    /** the container on the crane, and how far to the left it can go (right of here is Maxwell) */
    private static final int LOAD_X = 370, LOAD_Y = 84, LOAD_W = 108, LOAD_H = 110, LOAD_TRAVEL = 36;

    FoundryScene() {
        super(TitleLook.texture("foundry/scene"), .6F, .5F);
    }

    @Override
    protected void parts(GuiGraphics g, long millis, boolean moving) {
        double s = millis / 1000.0;
        if (moving) {
            layer(g, COLUMNS, wave(s, 5.1, 0) * .8F, 0, 0, W, H);
            layer(g, FURNACES, wave(s, 3.4, 1) * .55F + wave(s, 1.3, 0) * .2F, 0, 0, W, H);
            double lamp = s % 19;                                   // a loose contact in one lamp
            if (lamp < .08 || lamp > .2 && lamp < .26 || lamp > .5 && lamp < .75) layer(g, LAMP, 1, 0, 0, W, H);

            double frame = s / SECONDS_PER_INGOT % 1 * FRAMES;
            ingots(g, (int) frame, 1);
            ingots(g, ((int) frame + 1) % FRAMES, (float) (frame % 1));
            embers(g, s);
            if (eyesShut(s)) layer(g, BLINK, 1, 500, 70, 16, 14);
        }
        g.setColor(1, 1, 1, 1);
        g.blit(CONTAINER, LOAD_X - (int) Math.round(travel(s) * LOAD_TRAVEL), LOAD_Y, 0, 0, LOAD_W, LOAD_H, LOAD_W, LOAD_H);
    }

    private static void ingots(GuiGraphics g, int frame, float alpha) {
        if (alpha < .01F) return;
        g.setColor(1, 1, 1, alpha);
        g.blit(INGOTS, INGOTS_X, INGOTS_Y, frame % COLUMNS_IN_SHEET * FRAME_W, frame / COLUMNS_IN_SHEET * FRAME_H, FRAME_W, FRAME_H,
                FRAME_W * COLUMNS_IN_SHEET, FRAME_H * FRAMES / COLUMNS_IN_SHEET);
    }

    /** 0 = where the picture has it, 1 = all the way left: waits, drives over in 9 seconds, waits, drives back. */
    private static double travel(double seconds) {
        double t = seconds % 44;
        double way = Mth.clamp(t < 26 ? (t - 8) / 9 : (39 - t) / 9, 0, 1);
        return way * way * (3 - 2 * way);
    }

    /** Sparks that rise from the pouring gates. */
    private static void embers(GuiGraphics g, double seconds) {
        g.setColor(1, 1, 1, 1);
        for (int i = 0; i < 16; i++) {
            double life = 3.2 + i * .37 % 2.1, run = seconds / life + i * .618, age = run % 1;
            int seed = (int) run * 31 + i * 17;
            double x = (i % 2 == 0 ? 397 : 455) + seed % 23 - 11 + Math.sin(age * 7 + i) * 4, y = 258 - age * (55 + seed % 40);
            int alpha = (int) (255 * Math.min(1, (1 - age) * 1.6));
            if (alpha > 8) g.fill((int) x, (int) y, (int) x + 1, (int) y + 1, alpha << 24 | (age < .35 ? 0xFFE0A0 : age < .7 ? 0xFF9A3C : 0xC8481C));
        }
    }
}
