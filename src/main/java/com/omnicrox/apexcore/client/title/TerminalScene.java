package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Green terminal: the control room above three Fusion Reactors MK IV and two rows of Bacterial Vats. Maxwell is on the night shift. */
final class TerminalScene extends TitleScene {

    private static final ResourceLocation RINGS = TitleLook.texture("terminal/rings"), GOO = TitleLook.texture("terminal/goo"),
            BEACONS = TitleLook.texture("terminal/beacons"), LAMPS_A = TitleLook.texture("terminal/lampsa"),
            LAMPS_B = TitleLook.texture("terminal/lampsb"), BLINK = TitleLook.texture("terminal/blink");

    /** the camera the picture was made with, for what moves along the light rings */
    private static final double LENS = 470, EYE_X = 424, EYE_Y = 40, RING_DROP = 7.8, RING_X = -3.5, RING_RADIUS = 4.25;
    private static final double[] RING_Z = { 34.5, 56.5, 78.5 };

    /** where bubbles rise in the goo: x, top, bottom */
    private static final int[][] BUBBLES = { { 304, 96, 110 }, { 285, 96, 110 }, { 253, 117, 134 }, { 628, 152, 177 }, { 503, 96, 110 },
            { 247, 117, 134 }, { 481, 84, 93 }, { 306, 96, 110 }, { 634, 152, 182 }, { 293, 96, 110 }, { 263, 117, 134 }, { 505, 96, 110 },
            { 275, 113, 129 }, { 318, 87, 96 }, { 269, 116, 133 }, { 352, 73, 80 }, { 630, 152, 174 }, { 498, 95, 109 }, { 281, 110, 125 },
            { 325, 87, 96 }, { 471, 73, 84 }, { 258, 117, 134 } };

    /** the monitor Maxwell sits on, and the landing pad in the game it runs */
    private static final int SCREEN_X = 507, SCREEN_Y = 160, SCREEN_W = 96, SCREEN_H = 81, PAD_X = 553, PAD_Y = 226, HILL_X = 577, HILL_Y = 213;
    private static final String[] LANDER = { "..#####..", ".##...##.", ".#..#..#.", ".##...##.", "#########", ".#.###.#.", "#..###..#", "#.......#" };
    private static final int BRIGHT = 0xFFC8FFDC, GREEN = 0xFF48E88A;
    private static final double GAME = 17, LANDED = 9, START = 12.5;

    TerminalScene() {
        super(TitleLook.texture("terminal/scene"), .75F, .6F);
    }

    @Override
    protected void parts(GuiGraphics g, long millis, boolean moving) {
        double s = millis / 1000.0;
        if (!moving) {
            lander(g, PAD_X, 192, 3);
            return;
        }
        layer(g, RINGS, wave(s, 3.1, 0) * .75F, 0, 0, W, H);
        layer(g, GOO, wave(s, 5.3, 1) * .8F, 0, 0, W, H);
        layer(g, BEACONS, wave(s, 2.2, 0), 0, 0, W, H);
        double lamps = s % 3.1;                                     // never both: each has the other's lamps in its glow
        if (lamps < .9) layer(g, LAMPS_A, 1, 0, 0, W, H);
        else if (lamps > 1.5 && lamps < 2.3) layer(g, LAMPS_B, 1, 0, 0, W, H);
        if (eyesShut(s)) layer(g, BLINK, 1, 580, 90, 30, 20);
        g.setColor(1, 1, 1, 1);
        plasma(g, s);
        bubbles(g, s);
        game(g, s);
        // the monitors' picture is drawn from top to bottom, slowly enough to see it
        int line = (int) (s * 22 % (SCREEN_H + 30));
        for (int i = 0; i < 6; i++) {
            int y = line - i;
            if (y > 1 && y < SCREEN_H - 2) g.fill(SCREEN_X + 2, SCREEN_Y + y, SCREEN_X + SCREEN_W - 2, SCREEN_Y + y + 1, 20 - i * 3 << 24 | 0x9CFFC0);
        }
    }

    /** Knots of brighter plasma that race around the light rings, and the same one on the console's little screen. */
    private static void plasma(GuiGraphics g, double seconds) {
        for (int ring = 0; ring < RING_Z.length; ring++) {
            for (int knot = 0; knot < 2; knot++) {
                for (int tail = 0; tail < 14; tail++) {
                    double angle = seconds * 2.3 + ring * 1.9 + knot * Math.PI - tail * .05;
                    double away = RING_Z[ring] + RING_RADIUS * Math.sin(angle);
                    int x = (int) (EYE_X + (RING_X + RING_RADIUS * Math.cos(angle)) * LENS / away), y = (int) (EYE_Y + RING_DROP * LENS / away);
                    int size = ring == 0 ? 2 : 1;
                    g.fill(x - size, y - 1, x + size, y + size, (14 - tail) * 15 << 24 | 0xFFFFFF);
                }
            }
        }
        double angle = seconds * 2.3;
        int x = (int) (280 + 22 * Math.cos(angle)), y = (int) (254.7 + 15 * Math.sin(angle));
        g.fill(x - 1, y - 1, x + 2, y + 2, BRIGHT);
    }

    private static void bubbles(GuiGraphics g, double seconds) {
        for (int i = 0; i < BUBBLES.length; i++) {
            int[] at = BUBBLES[i];
            int depth = at[2] - at[1];
            double run = seconds / (depth / (5.0 + i % 4)) + i * .618, age = run % 1;
            int size = depth > 11 && i % 3 == 0 ? 2 : 1, y = (int) (at[2] - age * depth), x = at[0] + (int) Math.round(Math.sin(seconds * 3 + i));
            g.fill(x, y, x + size, y + size, (int) (230 * Math.min(1, age * 4)) << 24 | 0xE6FFB8);
        }
    }

    /** The lander comes in, lands, rests, takes off again. Every third time it misses the pad. */
    private static void game(GuiGraphics g, double seconds) {
        double t = seconds % GAME;
        boolean misses = (int) (seconds / GAME) % 3 == 2;
        int goalX = misses ? HILL_X : PAD_X, goalY = misses ? HILL_Y : PAD_Y;
        if (t < LANDED) {
            double way = t / LANDED, smooth = way * way * (3 - 2 * way), down = misses ? way * way : 1 - Math.pow(1 - way, 1.7);
            double sway = Math.sin(seconds * 1.7) * 3 * (1 - way);
            boolean burns = !misses && (way > .72 || Math.sin(seconds * 2.6) > -.1) || misses && way < .4;
            lander(g, (int) Math.round(556 + (goalX - 556) * smooth - 24 * Math.sin(way * Math.PI) * way + sway), (int) Math.round(152 + (goalY - 152) * down), burns ? 1 + (int) (seconds * 14) % 3 : 0);
        } else if (misses) {
            debris(g, t - LANDED);
        } else if (t < START) {
            lander(g, PAD_X, PAD_Y, 0);
        } else {
            double up = t - START;
            lander(g, (int) (PAD_X + up * up * 1.5), (int) (PAD_Y - up * up * 5.5), 2 + (int) (seconds * 14) % 3);
        }
    }

    private static void lander(GuiGraphics g, int x, int y, int flame) {
        for (int row = 0; row < LANDER.length; row++) {
            for (int column = 0; column < 9; column++) {
                if (LANDER[row].charAt(column) == '#') dot(g, x - 4 + column, y + row, BRIGHT);
            }
        }
        for (int i = 0; i < flame * 2; i++) {
            int half = i < flame ? 1 : 0;
            for (int dx = -half; dx <= half; dx++) dot(g, x + dx, y + 8 + i, i == 0 ? BRIGHT : GREEN);
        }
    }

    private static void debris(GuiGraphics g, double age) {
        if (age > 2.4) return;
        for (int i = 0; i < 18; i++) {
            double angle = .3 + i * .15, speed = 14 + i * 17 % 23;
            dot(g, (int) (HILL_X + Math.cos(angle) * speed * age), (int) (HILL_Y + 6 - Math.sin(angle) * speed * age + 9 * age * age), i % 3 == 0 ? BRIGHT : GREEN);
        }
    }

    /** a pixel of the game, only where the monitor's glass is */
    private static void dot(GuiGraphics g, int x, int y, int color) {
        if (x > SCREEN_X + 1 && x < SCREEN_X + SCREEN_W - 2 && y > SCREEN_Y + 2 && y < SCREEN_Y + SCREEN_H - 3) g.fill(x, y, x + 1, y + 1, color);
    }
}
