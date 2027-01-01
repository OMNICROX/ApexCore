package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.platform.NativeImage;
import com.omnicrox.apexcore.ApexCore;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Blueprint: a drafting table at night, where a line of light turns the drawing of GTAA's Leviathan Assembly Dock into the
 * real one. It was built cheaply, so it doesn't last.
 */
final class BlueprintScene extends TitleScene {

    private static final ResourceLocation LIT = TitleLook.texture("blueprint/lit"), GLOW = TitleLook.texture("blueprint/glow"),
            BLINK = TitleLook.texture("blueprint/blink"), DOCK = new ResourceLocation(ApexCore.MOD_ID, "title/blueprint_dock");

    /** where the dock is in the picture, and its length: the line passes {@link #STEPS} places, two for each block */
    private static final int DOCK_X = 285, DOCK_Y = 61, DOCK_W = 333, DOCK_H = 223, STEPS = 214;
    /** the line's place on the picture: at the start, and how far each step moves it */
    private static final double LINE_X = 306.5, LINE_STEP = 1.277;

    /** seconds: only the drawing, the line builds, the dock stands there, it falls apart */
    private static final double DRAWING = 2.5, BUILDING = 20, READY = 11, CRUMBLING = 9.5;
    /** pixels along a side of a block that falls off */
    private static final int SIZE = 3;
    private static final int HALF_BUILT = 113, NOTHING = -10, ALL = STEPS + 10;

    /** the dock as far as it is built; the line changes a few of its pixels at a time */
    @Nullable
    private Dock dock;
    private boolean broken;

    BlueprintScene() {
        super(TitleLook.texture("blueprint/scene"), .75F, .6F);
    }

    @Override
    protected void parts(GuiGraphics g, long millis, boolean moving) {
        double s = millis / 1000.0, t = s % (DRAWING + BUILDING + READY + CRUMBLING), line, ready = 0, falling = 0;
        if (!moving) {
            line = HALF_BUILT;
        } else if (t < DRAWING) {
            line = NOTHING;
        } else if (t < DRAWING + BUILDING) {
            line = NOTHING + (ALL - NOTHING) * (t - DRAWING) / BUILDING;
        } else if (t < DRAWING + BUILDING + READY) {
            line = ALL;
            ready = t - DRAWING - BUILDING;
        } else {
            line = ALL;
            falling = t - DRAWING - BUILDING - READY;
        }

        if (dock == null && !broken) load();
        if (dock != null && line > 0) {
            if (falling > 0) dock.crumble(falling);
            else dock.build((int) line);
            g.setColor(1, 1, 1, 1);
            g.blit(DOCK, DOCK_X, DOCK_Y, 0, 0, DOCK_W, DOCK_H, DOCK_W, DOCK_H);
        }
        if (ready > 0) {
            // its lights come on when it is done and breathe, until they start to flicker and fail
            double on = Math.min(1, ready / .4), left = READY - ready;
            if (left < 1.6) on = left > .25 && Math.sin(ready * 47) + Math.sin(ready * 29) > .2 ? .9 : 0;
            layer(g, LIT, (float) (on * (.35 + .65 * wave(ready, 3.4, 1.35))), 0, 0, W, H);
        }
        if (line > 0 && line < STEPS) {
            float ends = (float) Math.min(1, Math.min(line, STEPS - line) / 12);
            g.setColor(1, 1, 1, ends * (moving ? .8F + .2F * wave(s, .7, 0) : .8F));
            int tall = 210 - (int) (line * .42);                   // the dock gets lower towards its end
            g.blit(GLOW, (int) Math.round(LINE_X + line * LINE_STEP) - 48, 282 - tall, 96, tall, 0, 0, 96, 200, 96, 200);
        }
        if (moving && (eyesShut(s) || falling > 2.3 && falling < 2.9)) layer(g, BLINK, 1, 600, 286, 30, 14);
        g.setColor(1, 1, 1, 1);
        if (moving) dust(g, s);
        if (falling > 0) clouds(g, falling);
    }

    /** dust in the lamp's light */
    private static void dust(GuiGraphics g, double seconds) {
        for (int i = 0; i < 16; i++) {
            double life = 9 + i % 5, age = (seconds / life + i * .618) % 1;
            int x = (int) (520 + (i * 37 % 90) - 20 * age + 5 * Math.sin(seconds * .5 + i * 2)), y = (int) (62 + (i * 53 % 70) + 34 * age);
            g.fill(x, y, x + 1, y + 1, (int) (90 * Math.sin(age * Math.PI)) << 24 | 0xFFE8B8);
        }
    }

    /** what the falling blocks stir up from the table */
    private static void clouds(GuiGraphics g, double falling) {
        for (int i = 0; i < 90; i++) {
            double age = falling - 2.2 - i * .035, life = 1.5 + i % 4 * .3;
            if (age < 0 || age > life) continue;
            double way = age / life, out = 1 - (1 - way) * (1 - way);
            int x = (int) (318 + i * 97 % 262 + (i % 7 - 3) * 7 * out), y = (int) (232 + i * 31 % 44 - (10 + i % 5 * 5) * out), size = 2 + (int) (way * (4 + i % 4));
            g.fill(x - size, y - size / 2, x + size, y + size / 2 + 1, (int) (84 * (1 - way)) << 24 | 0xBFD4EE);
        }
    }

    private void load() {
        try (NativeImage order = read("order")) {
            NativeImage built = read("built");
            if (order.getWidth() != DOCK_W || order.getHeight() != DOCK_H || built.getWidth() != DOCK_W || built.getHeight() != DOCK_H) {
                built.close();
                throw new IOException("a resource pack changed the size of blueprint/built.png or order.png");
            }
            dock = new Dock(order, built);
            Minecraft.getInstance().getTextureManager().register(DOCK, dock.texture);
        } catch (IOException e) {
            broken = true;                                         // the drawing alone is still a title screen
            ApexCore.LOGGER.warn("The blueprint title screen can't show its dock", e);
        }
    }

    private static NativeImage read(String name) throws IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(TitleLook.texture("blueprint/" + name))) {
            return NativeImage.read(in);
        }
    }

    private static final class Dock {

        private static final int LINE = 0xFFFFF0D2;                // like all of NativeImage's colors: alpha, blue, green, red

        private final int[] order = new int[DOCK_W * DOCK_H], colors = new int[DOCK_W * DOCK_H];
        private final boolean[] metal = new boolean[DOCK_W * DOCK_H];
        private final DynamicTexture texture = new DynamicTexture(DOCK_W, DOCK_H, true);
        private final int[] picture = new int[DOCK_W * DOCK_H];
        private final List<Piece> pieces;
        private int shown = NOTHING;

        /**
         * @param when red: the step at which a pixel turns from line to metal, 0 = never; green: it is the dock, not its
         *             shadow; blue: the row of pixels where the table is under that block
         */
        Dock(NativeImage when, NativeImage built) {
            int[] ground = new int[order.length];
            for (int i = 0; i < order.length; i++) {
                int pixel = when.getPixelRGBA(i % DOCK_W, i / DOCK_W);
                order[i] = pixel & 255;
                metal[i] = (pixel >> 8 & 255) > 127;
                ground[i] = pixel >> 16 & 255;
                colors[i] = built.getPixelRGBA(i % DOCK_W, i / DOCK_W);
            }
            built.close();
            pieces = breakUp(ground);
        }

        void build(int line) {
            NativeImage pixels = texture.getPixels();
            if (line == shown || pixels == null) return;
            shown = line;
            for (int i = 0; i < order.length; i++) {
                int color = order[i] == 0 || order[i] > line ? 0 : metal[i] && order[i] > line - 3 ? LINE : colors[i];
                pixels.setPixelRGBA(i % DOCK_W, i / DOCK_W, color);
            }
            texture.upload();
        }

        /** Cuts the dock into pieces of about one block each, and decides when each one lets go and where it ends up. */
        private List<Piece> breakUp(int[] ground) {
            Random random = new Random(64);
            List<Piece> all = new ArrayList<>();
            for (int y = 0; y < DOCK_H; y += SIZE) {
                for (int x = 0; x < DOCK_W; x += SIZE) {
                    int[] pixels = new int[SIZE * SIZE];
                    int land = 0, count = 0;
                    for (int i = 0; i < pixels.length; i++) {
                        int px = x + i % SIZE, py = y + i / SIZE, at = py * DOCK_W + px;
                        if (px >= DOCK_W || py >= DOCK_H || !metal[at] || order[at] == 0) continue;
                        pixels[i] = colors[at];
                        land += ground[at];
                        count++;
                    }
                    if (count == 0) continue;
                    land /= count;
                    // whole lumps come loose, the high ones first, and stay in one piece until they hit the table
                    Random lump = new Random((x + y / 24 % 2 * 9) / 18 * 7349L + y / 24 * 911L + 5);
                    lump.nextInt();
                    double high = Math.min(1, Math.max(0, land - y) / 150.0);
                    double start = 1.7 + (1 - high) * 1.5 + lump.nextDouble() * 1.9 + (random.nextInt(8) == 0 ? random.nextDouble() * .3 : 0);
                    all.add(new Piece(pixels, x, y, land, start, (lump.nextDouble() - .5) * 22, random.nextInt(1000)));
                }
            }
            // it starts with a few single blocks that just drop off
            for (int i = 0; i < 9; i++) {
                Piece piece = all.get(random.nextInt(all.size()));
                if (piece.land - piece.y > 40) piece.start = .15 + i * .17;
            }
            // what lands later lies on what is there already
            Map<Integer, Integer> heaps = new HashMap<>();
            all.sort(Comparator.comparingDouble(Piece::landing));
            for (Piece piece : all) {
                int place = (int) (piece.x + piece.drift * piece.fall() + piece.roll()) / 6 * 100 + piece.land / 8, under = heaps.merge(place, 1, Integer::sum);
                piece.rest = Math.max(piece.y, piece.land - SIZE + piece.seed % 4 - (int) Math.min(16, under * 1.1)) + (piece.land - piece.y > 12 ? piece.seed / 10 % 9 - 3 : 0);
            }
            all.sort(Comparator.comparingInt(piece -> piece.land));    // the near ones are drawn last
            return all;
        }

        void crumble(double seconds) {
            int frame = STEPS * 2 + (int) (seconds * 40);
            NativeImage pixels = texture.getPixels();
            if (frame == shown || pixels == null) return;
            shown = frame;
            double shade = 1 - (seconds - 1.8) / 2.6, gone = (seconds - 7.2) / 1.9;
            for (int i = 0; i < picture.length; i++) {
                // its shadow on the table gets thinner along with it
                picture[i] = metal[i] || order[i] == 0 || speckle(i) > shade ? 0 : colors[i];
            }
            for (Piece piece : pieces) piece.draw(picture, seconds, gone);
            for (int i = 0; i < picture.length; i++) pixels.setPixelRGBA(i % DOCK_W, i / DOCK_W, picture[i]);
            texture.upload();
        }

        /** 0 to 1, always the same for the same number */
        private static double speckle(int i) {
            return (i * 0x9E3779B1 >>> 8 & 1023) / 1023.0;
        }
    }

    /** a block of the dock that falls down */
    private static final class Piece {

        private static final double GRAVITY = 300;

        private final int[] pixels;
        private final int x, y, land, seed;
        private final double drift;
        private double start;
        private int rest;

        Piece(int[] pixels, int x, int y, int land, double start, double drift, int seed) {
            this.pixels = pixels;
            this.x = x;
            this.y = y;
            this.land = land;
            this.start = start;
            this.drift = drift;
            this.seed = seed;
        }

        /** how long it falls */
        double fall() {
            return Math.sqrt(2.0 * Math.max(0, land - SIZE - y) / GRAVITY);
        }

        /** how far it rolls on the table; the more it fell, the further */
        double roll() {
            double wide = (seed % 100 - 49.5) / 49.5;
            return wide * Math.abs(wide) * 34 * fall();
        }

        double landing() {
            return start + fall();
        }

        void draw(int[] picture, double seconds, double gone) {
            if (Dock.speckle(seed * 31 + x) < gone) return;            // the rubble goes piece by piece in the end
            double age = seconds - start, down = Math.sqrt(2.0 * Math.max(0, rest - y) / GRAVITY);
            int left = x, top = y, turn = 0;
            if (age > 0) {
                double air = Math.min(age, down), hop = Math.min(.36, down * .4), after = age - down;
                left += (int) Math.round(drift * air);
                top += (int) (GRAVITY / 2 * air * air);
                if (after >= 0) {
                    top = rest;
                    double jump = Math.min(after, hop);                // one small hop, then it lies still
                    top -= (int) (GRAVITY / 2 * jump * (hop - jump));
                    left += (int) Math.round(roll() * (hop > 0 ? jump / hop : 0));
                    turn = 1 + (int) (jump * 14) + seed;
                }
            }
            boolean loose = turn > 0 && land - y > 6;
            for (int i = 0; i < pixels.length; i++) {
                int color = pixels[loose ? turned(i, turn & 3) : i], px = left + i % SIZE, py = top + i / SIZE;
                if (color != 0 && px >= 0 && px < DOCK_W && py >= 0 && py < DOCK_H) picture[py * DOCK_W + px] = loose ? dim(color, turn) : color;
            }
        }

        /** the same square, turned by a quarter as often as asked */
        private static int turned(int i, int quarters) {
            int column = i % SIZE, row = i / SIZE;
            for (; quarters > 0; quarters--) {
                int before = column;
                column = SIZE - 1 - row;
                row = before;
            }
            return row * SIZE + column;
        }

        /** a tumbling block catches the lamp now and then */
        private static int dim(int color, int turn) {
            int light = 62 + turn * 37 % 48;
            int blue = (color >> 16 & 255) * light / 100, green = (color >> 8 & 255) * light / 100, red = (color & 255) * light / 100;
            return 0xFF000000 | Math.min(255, blue) << 16 | Math.min(255, green) << 8 | Math.min(255, red);
        }
    }
}
