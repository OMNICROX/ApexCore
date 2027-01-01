package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;

/**
 * What a {@link TitleLook}'s buttons do when they are pointed at and clicked. A click plays for a moment before the button
 * does its work, or nobody would see it: Minecraft opens the next screen at once.
 */
abstract class ButtonEffect {

    /** seconds between the click and what the button does */
    final float seconds;
    final SoundEvent sound;
    final float pitch, volume;

    ButtonEffect(float seconds, SoundEvent sound, float pitch, float volume) {
        this.seconds = seconds;
        this.sound = sound;
        this.pitch = pitch;
        this.volume = volume;
    }

    /** on the button, behind its words; 0, 0 is the button's corner */
    abstract void under(GuiGraphics g, Touch t);

    /** over everything else, may leave the button; 0, 0 is the button's corner */
    abstract void above(GuiGraphics g, Touch t);

    void label(GuiGraphics g, Touch t, Font font, String text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    /** whether a click pushes the button in, as a pixel */
    boolean pushed(Touch t) {
        return t.pressed >= 0 && t.pressed < .12F;
    }

    interface Pixels {
        /** @return the color with its alpha, 0 for nothing */
        int at(int x, int y);
    }

    /** Fills the button's face pixel by pixel, in as few pieces as it takes. */
    static void field(GuiGraphics g, Touch t, int border, Pixels pixels) {
        g.drawManaged(() -> {
            for (int y = border; y < t.h - border; y++) {
                int from = border, color = pixels.at(border, y);
                for (int x = border + 1; x <= t.w - border; x++) {
                    int next = x < t.w - border ? pixels.at(x, y) : 0;
                    if (next == color && x < t.w - border) continue;
                    if (color >>> 24 != 0) g.fill(from, y, x, y + 1, color);
                    from = x;
                    color = next;
                }
            }
        });
    }

    static void dot(GuiGraphics g, float x, float y, int size, int rgb, float alpha) {
        int a = alpha(alpha), left = Math.round(x), top = Math.round(y);
        if (a != 0) g.fill(left, top, left + size, top + size, rgb & 0xFFFFFF | a);
    }

    static int alpha(float alpha) {
        int a = (int) (Mth.clamp(alpha, 0, 1) * 255);
        return a < 6 ? 0 : a << 24;
    }

    /** a number from 0 to 1 that is always the same for the same two */
    static float chance(int a, int b) {
        int n = a * 374761393 + b * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65536F;
    }

    private static final int[] BAYER = { 0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5 };

    /** Rounds to one of a few steps, with a checked pattern between them: the way light looks in the pictures behind the menu. */
    static float steps(float value, int steps, int x, int y) {
        return Mth.clamp(Mth.floor(value * steps + (BAYER[(y & 3) * 4 + (x & 3)] + .5F) / 16) / (float) steps, 0, 1);
    }

    static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    static int mix(int from, int to, float way) {
        way = Mth.clamp(way, 0, 1);
        int r = (int) Mth.lerp(way, from >> 16 & 255, to >> 16 & 255), g = (int) Mth.lerp(way, from >> 8 & 255, to >> 8 & 255);
        return r << 16 | g << 8 | (int) Mth.lerp(way, from & 255, to & 255);
    }
}
