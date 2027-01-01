package com.omnicrox.apexcore.client.title;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Blueprint: a white pencil draws around the button and measures it. A click stamps it. */
final class BlueprintEffect extends ButtonEffect {

    private static final int LINE = 0xF4FAFF, INK = 0xF05A48;
    private static final float FALLS = .1F;
    /** the pencil, its tip in the lower left corner: g graphite, w wood, light and dark side of the white wood, b its band */
    private static final String[] PENCIL = {
            "........bb.",
            ".......bddb",
            "......llddb",
            ".....llldd.",
            "....llldd..",
            "...llldd...",
            "..wlldd....",
            ".wwwdd.....",
            ".gwww......",
            "gg.........", };

    BlueprintEffect() {
        super(.42F, SoundEvents.WOOD_PLACE, .7F, .9F);
    }

    @Override
    void under(GuiGraphics g, Touch t) {
        float runs = t.over * 380;
        field(g, t, 2, (x, y) -> {
            if (x > t.textFrom - 4 && x < t.textTo + 3 || (x + y) % 4 != 0) return 0;
            float there = Mth.clamp((runs - Math.abs(x - t.fromX)) / 30, 0, 1);
            return 0x8FC4F4 | alpha(t.lit * there * .3F);
        });
        // from the words to both edges, as a drawing says how long a thing is
        int y = t.h / 2;
        g.drawManaged(() -> {
            measure(g, t, t.textFrom - 6, 4, y);
            measure(g, t, t.textTo + 5, t.w - 5, y);
        });
    }

    private static void measure(GuiGraphics g, Touch t, int from, int to, int y) {
        int step = to > from ? 1 : -1;
        if (Math.abs(to - from) < 8 || step > 0 != to > t.w / 2) return;
        int end = from + Math.round((to - from) * smooth((t.over - .08F) / .22F));
        int color = LINE | alpha(t.lit * .85F);
        g.fill(Math.min(from, end), y, Math.max(from, end) + 1, y + 1, color);
        for (int k = 1; k <= 2; k++) {
            g.fill(end - step * k, y - k, end - step * k + 1, y - k + 1, color);
            g.fill(end - step * k, y + k, end - step * k + 1, y + k + 1, color);
        }
    }

    /** a spot on the line around the button, counted clockwise from its upper left corner */
    private static float[] around(Touch t, float at) {
        float w = t.w + 1, h = t.h + 1, all = 2 * (w + h);
        at = (at % all + all) % all;
        if (at < w) return new float[] { at - 1, -1 };
        if (at < w + h) return new float[] { w - 1, at - w - 1 };
        if (at < 2 * w + h) return new float[] { w - 1 - (at - w - h), h - 1 };
        return new float[] { -1, h - 1 - (at - 2 * w - h) };
    }

    @Override
    void above(GuiGraphics g, Touch t) {
        float w = t.w + 1, h = t.h + 1, all = 2 * (w + h);
        // it starts at the edge the pointer came over
        float start = Math.min(t.fromX, t.w - t.fromX) < Math.min(t.fromY, t.h - t.fromY) ? t.fromX < t.w / 2F ? all - 1 - t.fromY : w + t.fromY
                : t.fromY < t.h / 2F ? t.fromX : 2 * w + h - t.fromX;
        float takes = .16F + all / 1500, drawn = all * smooth(t.over / takes);
        g.drawManaged(() -> {
            for (int k = 0; k < drawn; k++) {
                float[] at = around(t, start + k);
                dot(g, at[0], at[1], 1, LINE, t.lit * (chance(k / 3, 60) < .12F ? .55F : 1));
            }
            if (drawn >= all) {                                    // lines that cross at the corners, as in a drawing made by hand
                for (int d = 2; d < 5; d++) {
                    for (int side = 0; side < 4; side++) {
                        boolean right = side % 2 == 1, low = side > 1;
                        dot(g, right ? w - 1 + d - 1 : -d, low ? h - 1 : -1, 1, LINE, t.lit * (1.2F - d * .22F));
                        dot(g, right ? w - 1 : -1, low ? h - 1 + d - 1 : -d, 1, LINE, t.lit * (1.2F - d * .22F));
                    }
                }
            }
            float lifts = Mth.clamp((t.over - takes) / .18F, 0, 1);
            if (lifts < 1 && t.pressed < 0) {
                float[] tip = around(t, start + drawn);
                for (int row = 0; row < PENCIL.length; row++) {
                    for (int column = 0; column < 11; column++) {
                        int color = switch (PENCIL[row].charAt(column)) {
                            case 'g' -> 0x3A4048;
                            case 'w' -> 0xD9B98C;
                            case 'l' -> 0xFFFFFF;
                            case 'd' -> 0xB9C4D0;
                            case 'b' -> 0xE8C050;
                            default -> -1;
                        };
                        if (color >= 0) dot(g, tip[0] + column + lifts * 5, tip[1] - 9 + row - lifts * 5, 1, color, t.lit * (1 - lifts));
                    }
                }
            }
        });
        if (t.pressed >= 0) stamp(g, t);
    }

    private void stamp(GuiGraphics g, Touch t) {
        Font font = Minecraft.getInstance().font;
        String word = Component.translatable("apexcore.title.stamp").getString();
        // beside the words; where there is no room for that, a small one with a tick, on the edge of the button or over a picture
        float room = t.w - 4 - t.textTo;
        boolean small = room < font.width(word) + 8;
        int half = small ? 7 : font.width(word) / 2 + 4, tall = 7;
        float x = !small ? t.textTo + 2 + room / 2 : t.w < 40 ? t.w / 2F : Math.max(t.textTo + 11, t.w - 7), y = t.h / 2F;
        float fall = Mth.clamp(t.pressed / FALLS, 0, 1), size = Mth.lerp(fall * fall, 2.3F, 1), ink = fall < 1 ? .25F + .5F * fall : Mth.clamp((1.1F - t.pressed) * 4, 0, 1);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(small ? -4 : -8));
        g.pose().scale(size, size, 1);
        int color = INK | alpha(ink);
        g.fill(-half, -tall, half, tall, 0x0F2C58 | alpha(ink * .8F));
        g.renderOutline(-half, -tall, half * 2, tall * 2, color);
        g.renderOutline(-half - 2, -tall - 2, half * 2 + 4, tall * 2 + 4, INK | alpha(ink * .8F));
        if (small) {
            for (int k = 0; k < 8; k++) g.fill(-4 + k, k < 3 ? -1 + k : 3 - k, -3 + k, k < 3 ? 1 + k : 5 - k, color);
        } else {
            g.drawString(font, word, -font.width(word) / 2, -4, color, false);
        }
        g.pose().popPose();
        if (fall < 1) return;
        float age = t.pressed - FALLS;
        g.drawManaged(() -> {
            for (int i = 0; i < 18 && age < .25F; i++) {
                float angle = Mth.TWO_PI * chance(i, 61), far = 1 + age * (30 + 50 * chance(i, 62)) * (1 - age * 1.6F);
                dot(g, x + Mth.cos(angle) * (half + far), y + Mth.sin(angle) * (tall + 2 + far * .6F), i % 4 == 0 ? 2 : 1, i % 3 == 0 ? LINE : INK, 1 - age * 4);
            }
        });
    }

    @Override
    boolean pushed(Touch t) {
        return t.pressed >= FALLS && t.pressed < FALLS + .1F;
    }
}
