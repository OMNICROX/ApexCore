package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Apex Night: the city of multiblocks under the mountain, with Maxwell in the grass. */
final class NightScene extends TitleScene {

    private static final ResourceLocation CLIMBER = TitleLook.texture("night/climber"),
            CRYSTAL = TitleLook.texture("night/crystal"), BLINK = TitleLook.texture("night/blink");
    private static final ResourceLocation[] BEACONS = { TitleLook.texture("night/beacons_0"), TitleLook.texture("night/beacons_1") };
    private static final ResourceLocation[] STARS = { TitleLook.texture("night/stars_0"), TitleLook.texture("night/stars_1") };

    /** the space elevator's cable, and the elevated rail along the water (a straight line in the picture) */
    private static final int CABLE_X = 402, CABLE_FOOT = 57;
    private static final int RAIL_FROM = 240, RAIL_TO = 503, TRAIN = 19;

    NightScene() {
        // what doesn't fit goes at the left (behind the panel) and at the top (empty sky) first
        super(TitleLook.texture("night/scene"), .75F, .8F);
    }

    @Override
    protected void parts(GuiGraphics g, long millis, boolean moving) {
        if (!moving) return;
        double s = millis / 1000.0;
        for (int i = 0; i < 2; i++) {
            layer(g, STARS[i], wave(s, i == 0 ? 3.7 : 5.3, i), 0, 0, W, 190);
            // aircraft lights: on for most of the beat, then out
            double beat = (s / 2.6 + i * .5) % 1;
            layer(g, BEACONS[i], (float) Mth.clamp(Math.min(beat - .62, 1 - beat) * 9, 0, 1), 0, 200, W, 160);
        }
        layer(g, CRYSTAL, wave(s, 6.5, 0), 380, 240, 120, 120);
        if (eyesShut(s)) layer(g, BLINK, 1, 584, 310, 20, 12);

        double lift = s % 34 / 26;                                  // up into the stars, then the next one leaves
        if (lift < 1) {
            int y = CABLE_FOOT - (int) (lift * (CABLE_FOOT + 9));
            g.setColor(1, 1, 1, (float) Math.min(1, Math.min(lift * 12, .35 + y / 40.0)));
            g.blit(CLIMBER, CABLE_X - 8, y - 8, 0, 0, 17, 17, 17, 17);
        }

        double run = s % 23 / 9;
        if (run < 1) {
            boolean back = (int) (s / 23) % 2 == 1;
            train(g, RAIL_FROM - TRAIN + (int) ((back ? 1 - run : run) * (RAIL_TO - RAIL_FROM + 2 * TRAIN)), back);
        }
    }

    private static void train(GuiGraphics g, int x0, boolean back) {
        g.setColor(1, 1, 1, 1);
        for (int i = 0; i < TRAIN; i++) {
            int x = x0 + i, y = (int) (298.03 + (x - 50.04) * .04531) - 3;
            if (x < RAIL_FROM || x > RAIL_TO) continue;
            boolean head = i == (back ? 0 : TRAIN - 1), gap = i % 7 == 6;
            g.fill(x, y, x + 1, y + 1, gap ? 0xFF10141C : 0xFF8E9DB2);
            g.fill(x, y + 1, x + 1, y + 2, head ? 0xFFF4FBFF : gap ? 0xFF10141C : i % 7 % 2 == 1 ? 0xFFFFD08A : 0xFF3A4454);
            g.fill(x, y + 2, x + 1, y + 3, 0xFF252C38);
        }
    }
}
