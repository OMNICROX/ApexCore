package com.omnicrox.apexcore.client.title;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;

/**
 * The city on Apex Night's buttons: small drawings of what stands in the picture behind the menu, a different street for every button.
 * Drawings are letter maps: # wall, o something round, = steel, w a window, r a red lamp, c cyan, v violet and g gold light, k y t the cat.
 */
final class Skyline {

    private enum Does { NOTHING, STEAM, SMOKE, CRANE, EYE, LIFT }

    private record Building(Does does, int wide, String... rows) {}

    private static final Building[] ALL = {
            new Building(Does.STEAM, 11, // cooling tower
                    "..ooooooo..",
                    "..=======..",
                    "...ooooo...",
                    "...ooooo...",
                    "...ooooo...",
                    "..ooooooo..",
                    "..ooooooo..",
                    ".ooooooooo.",
                    ".ooooooooo.",
                    "ooowowowooo"),
            new Building(Does.EYE, 15, // the Eye in its ring
                    ".....ggggg.....",
                    "...gg.....gg...",
                    "..g.........g..",
                    ".g....vvv....g.",
                    ".g...vvvvv...g.",
                    "g....vvvvv....g",
                    ".g...vvvvv...g.",
                    ".g....vvv....g.",
                    "..g.........g..",
                    "...gg.....gg...",
                    ".....ggggg.....",
                    "......===......",
                    ".....#===#.....",
                    "...##w#w#w##..."),
            new Building(Does.NOTHING, 9, // tower in steps
                    "....r....",
                    "....=....",
                    "....=....",
                    "...###...",
                    "...#w#...",
                    "...#w#...",
                    "..#####..",
                    "..#w#w#..",
                    "..#w#w#..",
                    ".#vvvvv#.",
                    ".#w#w#w#.",
                    ".#w#w#w#.",
                    "#########",
                    "#w#w#w#w#",
                    "#w#w#w#w#"),
            new Building(Does.CRANE, 14,
                    "...r..........",
                    "...=..........",
                    "..=.===.......",
                    ".=.=...====...",
                    "==============",
                    "##.=..........",
                    "...=..........",
                    "...=..........",
                    "...=....#.#.#.",
                    "...=....#####.",
                    "...=....#w#w#.",
                    "...=....#####.",
                    "..===...#w#w#.",
                    ".#####..#####."),
            new Building(Does.SMOKE, 11, // boiler house
                    ".r.........",
                    "ooo...r....",
                    "ooo..ooo...",
                    "===..ooo...",
                    "ooo..===...",
                    "ooo..ooo...",
                    "ooo..ooo...",
                    "ooo..ooo.#.",
                    "ooo..ooo###",
                    "###########",
                    "#w#w#w#w#w#",
                    "###########"),
            new Building(Does.NOTHING, 13, // fusion dome
                    "......=......",
                    "....ooooo....",
                    "..ooooooooo..",
                    ".ooooooooooo.",
                    "ccccccccccccc",
                    ".ooooooooooo.",
                    ".owowowowowo."),
            new Building(Does.NOTHING, 13, // dish
                    "......c......",
                    "......=......",
                    "o.....=.....o",
                    "oo....=....oo",
                    ".oo...=...oo.",
                    "..ooooooooo..",
                    "....ooooo....",
                    "......=......",
                    ".....===.....",
                    "...###w###...",
                    "...#w###w#..."),
            new Building(Does.STEAM, 9, // distillation tower with its pipe
                    "...r.....",
                    "..ooo....",
                    ".=====...",
                    "..ooo==..",
                    "..owo.=..",
                    ".=====...",
                    "..ooo.=..",
                    "..owo.=..",
                    ".=====...",
                    "..ooo.=..",
                    "..owo.=..",
                    ".=====.o.",
                    "..ooo.ooo",
                    "######ooo"),
            new Building(Does.NOTHING, 13, // gas tanks
                    ".ooo.....ooo.",
                    "ooooo...ooooo",
                    "ooooo===ooooo",
                    "ooooo...ooooo",
                    ".ooo.....ooo.",
                    "=...=...=...=",
                    "=...=...=...="),
            new Building(Does.LIFT, 9, // space elevator, its cable goes on up
                    "....=....",
                    "....=....",
                    "....=....",
                    "....=....",
                    "....=....",
                    "....=....",
                    "....=....",
                    "....=....",
                    "...===...",
                    "...#w#...",
                    "..=====..",
                    ".#ccccc#.",
                    ".#w#w#w#.",
                    "#########",
                    "#w#w#w#w#"),
            new Building(Does.NOTHING, 13, // Maxwell on a hall
                    "...k..k......",
                    "...kkkk......",
                    "...ykky......",
                    "...kttkkkkk..",
                    "..kkttkkkkkk.",
                    "=============",
                    "#w#w#w#w#w#w#",
                    "#w#w#w#w#w#w#",
                    "#############"),
            new Building(Does.NOTHING, 6, // mast
                    "..r...",
                    "..=...",
                    ".===..",
                    "..=...",
                    "..=...",
                    "=====.",
                    "..=...",
                    "..=...",
                    ".=.=..",
                    ".=.=..",
                    "=...=."),
            new Building(Does.NOTHING, 7, // workshop with a saw tooth roof
                    "#..#..#",
                    "##.##.#",
                    "#######",
                    "#w#w#w#",
                    "#######") };

    private record Place(Building what, int seed, int x) {}

    private static final int[] WINDOWS = { 0xFFD08A, 0xFFD08A, 0xFFC060, 0x7DF0E0, 0xC79CFF };
    private static final int MOON = 0x8FA9CF, WALL = 0x27334A, DARK = 0x0D131F, STEEL = 0x5B6E8C, HAZE = 0x1C2A42;

    private final List<Place> places = new ArrayList<>();
    private final Touch t;
    private final int foot;

    Skyline(Touch t) {
        this.t = t;
        foot = t.h - 3;
        // the button's own order: the sizes of button and words are different everywhere
        int seed = t.w * 31 + t.textFrom * 7 + t.textTo;
        List<Integer> left = new ArrayList<>();
        for (int i = 0; i < ALL.length; i++) if (ALL[i].rows.length <= foot - 2) left.add(i);
        left.sort((a, b) -> Float.compare(ButtonEffect.chance(a, seed), ButtonEffect.chance(b, seed)));
        // the Eye is what one looks for first, so it has a place on every button that has room, once on this side, once on that
        boolean here = ButtonEffect.chance(seed, 2) < .5F;
        for (int side = 0; side < 2; side++) {
            if (here == (side == 0) && left.remove((Integer) 1)) left.add(0, 1);
            street(left, side == 0 ? 3 : t.textTo + 3, side == 0 ? t.textFrom - 3 : t.w - 3, seed);
        }
    }

    private void street(List<Integer> left, int from, int to, int seed) {
        List<Integer> chosen = new ArrayList<>();
        int room = to - from;
        for (var next = left.iterator(); next.hasNext();) {
            int i = next.next();
            if (ALL[i].wide > room) continue;
            room -= ALL[i].wide + 1;
            chosen.add(i);
            next.remove();
        }
        chosen.sort((a, b) -> Float.compare(ButtonEffect.chance(a, seed + 1), ButtonEffect.chance(b, seed + 1)));
        float gap = Math.max(0, room + 1) / (float) (chosen.size() + 1), x = from + gap;
        for (int i : chosen) {
            places.add(new Place(ALL[i], i, Math.round(x)));
            x += ALL[i].wide + 1 + gap;
        }
    }

    /** the far side of the town, only its outline in the haze; low where the words are */
    private void far(GuiGraphics g) {
        for (int x = 2; x < t.w - 2; x++) {
            int part = x / 5, in = x % 5, high = 2 + (int) (ButtonEffect.chance(part, t.w) * 4);
            switch ((int) (ButtonEffect.chance(part, t.w + 1) * 4)) {
                case 0 -> high += in == 2 ? 3 : in == 1 || in == 3 ? 1 : 0;    // a spire
                case 1 -> high += in / 2;                                     // a slanted roof
                case 2 -> high += in == 0 || in == 3 ? 2 : -1;                // two stacks
                default -> high -= in == 4 ? 2 : 0;
            }
            if (x > t.textFrom - 3 && x < t.textTo + 3) high = Math.min(high / 2, 3);
            high = Math.round(high * ButtonEffect.smooth(t.reached(x, 520, 40)));
            if (high > 0) g.fill(x, foot - high, x + 1, foot, HAZE | ButtonEffect.alpha(t.lit * .8F));
        }
    }

    /** @param star 0 to 1, how bright the shooting star lights everything up */
    void draw(GuiGraphics g, float star) {
        far(g);
        for (Place place : places) {
            int all = place.what.rows.length, x = place.x;
            int up = Math.round(all * ButtonEffect.smooth(t.reached(x + place.what.wide / 2F, 330, 70)));
            for (int row = 0; row < up; row++) {
                String line = place.what.rows[row];
                int from = 0, color = 0, y = foot - up + row;
                for (int i = 0; i <= place.what.wide; i++) {
                    int next = i < place.what.wide ? color(place, row, i, star) : 0;
                    if (next == color && i < line.length()) continue;
                    if (color != 0) g.fill(x + from, y, x + i, y + 1, color);
                    from = i;
                    color = next;
                }
            }
            if (up == all) moving(g, place, star);
        }
        // the line of light all of them stand at, with something quick on it
        float run = t.over * 95 % (t.w + 60) - 30;
        for (int x = 2; x < t.w - 2; x++) {
            float near = Math.max(0, 1 - Math.abs(x - run) / 13), on = t.lit * t.reached(x, 520, 10);
            g.fill(x, foot, x + 1, foot + 1, ButtonEffect.mix(0x3FB9B4, 0xF2FFFF, Math.max(near, star * .7F)) | ButtonEffect.alpha(on * (.5F + .5F * Math.max(near, star))));
        }
    }

    private static char at(Building b, int row, int i) {
        return row < 0 || i < 0 || i >= b.wide ? '.' : b.rows[row].charAt(i);
    }

    private int color(Place place, int row, int i, float star) {
        Building b = place.what;
        char c = at(b, row, i);
        if (c == '.') return 0;
        float glow = .5F + .5F * (float) Math.sin(t.over * 4 + place.seed);
        int rgb = switch (c) {
            case 'r' -> (t.over * .9F + ButtonEffect.chance(place.seed, 4)) % 1 < .55F ? 0xFF4A3A : 0x5A1C1E;
            case 'c' -> ButtonEffect.mix(0x4FD8D0, 0xC8FFFA, Math.max(glow * .5F, star));
            case 'v' -> violet(b, row, i, glow, star);
            case 'g' -> gold(row, i, star);
            case 'y' -> t.over % 3.1F < .12F ? 0x1B1B24 : 0xFFE27A;
            case 't' -> 0xE8EAF0;
            case 'k' -> at(b, row - 1, i) == '.' ? 0x7E8CA8 : 0x15151C;
            case '=' -> at(b, row - 1, i) == '.' ? 0x7F96B8 : STEEL;
            case 'w' -> window(place, row, i, star);
            default -> wall(b, row, i, c);
        };
        return rgb | ButtonEffect.alpha(t.lit);
    }

    /** The moon stands on the left: what is round gets darker all the way, what has corners has a light and a dark side. */
    private static int wall(Building b, int row, int i, char c) {
        int left = i, right = i;
        while (c == 'o' ? "ow".indexOf(at(b, row, left - 1)) >= 0 : "#w".indexOf(at(b, row, left - 1)) >= 0) left--;
        while (c == 'o' ? "ow".indexOf(at(b, row, right + 1)) >= 0 : "#w".indexOf(at(b, row, right + 1)) >= 0) right++;
        float way = right == left ? .4F : (i - left) / (float) (right - left);
        int rgb = c == 'o' ? ButtonEffect.mix(0x566C90, DARK, way * 1.1F) : i == left && right > left + 1 ? 0x43567A : way > .7F ? 0x182134 : WALL;
        return at(b, row - 1, i) == '.' ? ButtonEffect.mix(rgb, MOON, .7F - .35F * way) : rgb;
    }

    /** Dark until somebody comes home, one after the other; now and then one goes to bed and another gets up. */
    private int window(Place place, int row, int i, float star) {
        int key = place.seed * 512 + row * 16 + i;
        float comes = .22F + Math.abs(place.x - t.fromX) / 330 + ButtonEffect.chance(key, 3) * .8F;
        boolean awake = ButtonEffect.chance(key, 11 + (int) (t.over * .6F + ButtonEffect.chance(key, 5))) < .7F;
        return t.over > comes && awake || star > .4F ? WINDOWS[(int) (ButtonEffect.chance(key, 9) * WINDOWS.length)] : 0x0A0E17;
    }

    private static int violet(Building b, int row, int i, float glow, float star) {
        if (b.does != Does.EYE) return ButtonEffect.mix(0x9A5CF0, 0xE6CCFF, Math.max(glow * .5F, star));
        float far = (float) Math.hypot(i - 7, row - 5) / 2.9F;
        return ButtonEffect.mix(0xFFFFFF, 0x7A3CE0, far * (1.05F - .35F * glow - .6F * star));
    }

    /** a light that runs round the ring */
    private int gold(int row, int i, float star) {
        double turn = Math.atan2(row - 5, i - 7) / Math.PI / 2 - t.over * .8;
        float light = (float) (turn - Math.floor(turn));
        return ButtonEffect.mix(0x9A6A2C, 0xFFF0B8, Math.max(light * light * light, star));
    }

    private void moving(GuiGraphics g, Place place, float star) {
        int x = place.x, top = foot - place.what.rows.length;
        switch (place.what.does) {
            case CRANE -> {
                float way = .5F + .5F * (float) Math.sin(t.over * 1.1F), deep = .5F + .5F * (float) Math.sin(t.over * 1.7F + 1);
                int hook = x + 5 + Math.round(way * 7), rope = 1 + Math.round(deep * 1.5F);
                g.fill(hook, top + 5, hook + 1, top + 5 + rope, 0x9FB2CC | ButtonEffect.alpha(t.lit * .8F));
                ButtonEffect.dot(g, hook, top + 5 + rope, 1, 0xFFC060, t.lit);
            }
            case LIFT -> {
                for (int k = 0; k < 2; k++) {
                    float way = (t.over * .55F + k * .5F) % 1;
                    ButtonEffect.dot(g, x + 4, top + 8 - way * 8, 1, 0xA8FFF6, t.lit);
                    ButtonEffect.dot(g, x + 4, top + 9 - way * 8, 1, 0x4FD8D0, t.lit * .7F);
                }
            }
            default -> {}
        }
    }

    /** steam and smoke, which may leave the button */
    void clouds(GuiGraphics g) {
        for (Place place : places) {
            boolean smoke = place.what.does == Does.SMOKE;
            if (!smoke && place.what.does != Does.STEAM) continue;
            float since = t.over - .3F - Math.abs(place.x - t.fromX) / 330;
            int top = foot - place.what.rows.length;
            boolean wide = place.what.wide == 11 && !smoke;
            for (int k = 0; k < (wide ? 11 : 8); k++) {
                float at = since * .55F + ButtonEffect.chance(k, place.seed) , life = at % 1;
                if (since < 0 || at < 1 && life > since * .55F + .001F) continue;
                boolean second = smoke && k % 2 == 1;
                float x = place.x + (wide ? 3 + 4 * ButtonEffect.chance(k, 8) : smoke ? second ? 6 : 1 : 3) + life * life * 7 + (float) Math.sin(life * 5 + k) * .8F;
                float y = top + (second ? 1 : 0) - 1 - life * (wide ? 11 : 9);
                float thick = t.lit * Math.min(1, life * 6) * (1 - life) * (smoke ? .5F : .55F);
                ButtonEffect.dot(g, x, y, life > .3F ? 2 : 1, smoke ? 0x8A93A6 : 0xD6E2F4, thick);
            }
        }
    }
}
