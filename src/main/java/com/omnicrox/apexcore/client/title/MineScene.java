package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Mine: a Starcore Miner in a cave, and Maxwell with a pickaxe at a diamond vein. */
final class MineScene extends TitleScene {

    private static final ResourceLocation DRILL = TitleLook.texture("mine/drill"), LANTERNS = TitleLook.texture("mine/lanterns"),
            BLINK = TitleLook.texture("mine/blink"), PICKAXE = TitleLook.texture("mine/pickaxe"), ORE = TitleLook.texture("mine/ore");

    /** the pickaxe's sheet: at the rock, then four steps up, then just past the rock; it turns around the middle of a frame */
    private static final int SWING = 112, SWING_FRAMES = 6, MOUTH_X = 512, MOUTH_Y = 299;
    private static final int HIT_X = 552, HIT_Y = 287;
    /** one swing: how long each frame of the way stays, in seconds */
    private static final int[] FRAMES = { 0, 1, 2, 3, 4, 2, 5, 0 };
    private static final double[] SECONDS = { .55, .10, .10, .12, .32, .05, .09, .22 };
    private static final double SWING_SECONDS = 1.55, HIT_AT = 1.24;

    /** the belt: lumps of copper and diamond ore from the miner to the tunnel on the left */
    private static final int BELT_FROM = 344, BELT_Y = 209, LUMPS_APART = 51, LUMP_W = 8, LUMP_H = 6;

    private static final int[][] GLINTS = { { 601, 253 }, { 574, 262 }, { 563, 270 }, { 348, 87 }, { 596, 135 }, { 279, 202 }, { 545, 62 } };

    MineScene() {
        super(TitleLook.texture("mine/scene"), .6F, .75F);
    }

    @Override
    protected void parts(GuiGraphics g, long millis, boolean moving) {
        double s = millis / 1000.0;
        if (moving) {
            layer(g, DRILL, wave(s, 2.9, 0) * .8F, 0, 0, W, H);
            layer(g, LANTERNS, wave(s, 1.7, 0) * .22F + wave(s, .61, 1) * .14F, 0, 0, W, H);
            if (eyesShut(s)) layer(g, BLINK, 1, 500, 270, 30, 24);
        }
        g.setColor(1, 1, 1, 1);
        belt(g, s);
        double swing = s % SWING_SECONDS;
        boolean resting = s % 23 > 17;                              // he takes breaks
        int step = 0;
        if (moving && !resting) for (double t = swing; step < FRAMES.length - 1 && t >= SECONDS[step]; step++) t -= SECONDS[step];
        g.blit(PICKAXE, MOUTH_X - SWING / 2, MOUTH_Y - SWING / 2, FRAMES[step] * SWING, 0, SWING, SWING, SWING * SWING_FRAMES, SWING);
        if (!moving) return;
        double sinceHit = (s - HIT_AT) % SWING_SECONDS;
        if (!resting && s > HIT_AT && sinceHit < .55) chips(g, sinceHit, (int) ((s - HIT_AT) / SWING_SECONDS));
        glints(g, s);
        dust(g, s);
    }

    private static void belt(GuiGraphics g, double seconds) {
        int moved = (int) (seconds * 11 % LUMPS_APART);
        for (int x = BELT_FROM - moved, i = 0; x > -LUMP_W; x -= LUMPS_APART, i++) {
            g.blit(ORE, x, BELT_Y, 0, 0, LUMP_W, LUMP_H, LUMP_W * 2, LUMP_H);
            g.blit(ORE, x - 24, BELT_Y, LUMP_W, 0, LUMP_W, LUMP_H, LUMP_W * 2, LUMP_H);
        }
    }

    /** Sparks and crumbs where the pickaxe hits. */
    private static void chips(GuiGraphics g, double age, int swing) {
        if (age < .09) {
            g.fill(HIT_X - 2, HIT_Y - 1, HIT_X + 3, HIT_Y + 2, 0xC0FFE9B0);
            g.fill(HIT_X - 1, HIT_Y - 3, HIT_X + 2, HIT_Y + 4, 0xC0FFF6DC);
        }
        for (int i = 0; i < 16; i++) {
            int seed = swing % 1000 * 37 + i * 53;
            double angle = 1.7 + seed % 29 / 29.0 * 1.9, speed = 45 + seed % 41;
            int x = (int) (HIT_X + Math.cos(angle) * speed * age), y = (int) (HIT_Y - Math.sin(angle) * speed * age + 190 * age * age);
            int size = i % 4 < 2 ? 2 : 1;
            int color = i % 4 == 0 ? 0x5AE6DC : age < .12 ? 0xFFF6D0 : age < .3 ? 0xFFC060 : 0xF08030;
            g.fill(x, y, x + size, y + size, (int) (255 * Math.max(.05, 1 - age * 1.7)) << 24 | color);
        }
    }

    /** Now and then one of the ores catches the light. */
    private static void glints(GuiGraphics g, double seconds) {
        double beat = seconds / 1.3;
        float light = (float) Math.sin(beat % 1 * Math.PI);
        int[] at = GLINTS[(int) (beat * 1L) * 5 % GLINTS.length];
        int middle = (int) (light * 255), arm = (int) (light * 120), x = at[0], y = at[1];
        if (arm < 8) return;
        g.fill(x, y, x + 1, y + 1, middle << 24 | 0xF4FFFF);
        g.fill(x - 1, y, x, y + 1, arm << 24 | 0xC8F4FF);
        g.fill(x + 1, y, x + 2, y + 1, arm << 24 | 0xC8F4FF);
        g.fill(x, y - 1, x + 1, y, arm << 24 | 0xC8F4FF);
        g.fill(x, y + 1, x + 1, y + 2, arm << 24 | 0xC8F4FF);
    }

    /** Dust that sinks through the moonlight. */
    private static void dust(GuiGraphics g, double seconds) {
        for (int i = 0; i < 22; i++) {
            double run = seconds / (17 + i % 7) + i * .618, age = run % 1;
            int x = (int) (292 + i * 47 % 104 + Math.sin(seconds * .4 + i * 2) * 5), y = (int) (20 + age * 165);
            g.fill(x, y, x + 1, y + 1, (int) (95 * Math.sin(age * Math.PI)) << 24 | 0xC4DCF4);
        }
    }
}
