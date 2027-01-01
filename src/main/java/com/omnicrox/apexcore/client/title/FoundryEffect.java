package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Foundry: the steel gets hot where the pointer is, and the heat creeps on. A click is a hammer blow with sparks. */
final class FoundryEffect extends ButtonEffect {

    FoundryEffect() {
        super(.28F, SoundEvents.ANVIL_LAND, 1.7F, .3F);
    }

    /** hot steel: dull red, orange, yellow, white */
    private static int glow(float heat) {
        return heat < .4F ? mix(0x9A2F10, 0xE8661C, heat / .4F) : heat < .75F ? mix(0xE8661C, 0xFFC04A, (heat - .4F) / .35F) : mix(0xFFC04A, 0xFFF6DC, (heat - .75F) / .25F);
    }

    @Override
    void under(GuiGraphics g, Touch t) {
        float reach = 14 + 44 * smooth(t.over / .8F), ring = t.pressed * 420, cools = 1 - Mth.clamp(t.pressed / .5F, 0, 1);
        field(g, t, 2, (x, y) -> {
            float far = (float) Math.hypot(x - t.px, (y - t.py) * 1.5F), heat = Math.max(0, 1 - far / reach) * .72F;
            // it lies in the lower edge like metal in a mould, and moves a little
            float edge = Mth.clamp((y - t.h + 7) / 5F, 0, 1) * t.reached(x, 260, 60);
            heat += edge * (.5F + .13F * Mth.sin(x * .19F + t.over * 3.1F) + .1F * Mth.sin(x * .43F - t.over * 4.3F));
            if (t.pressed >= 0) heat += cools * (far < ring ? .55F * cools : 0) + cools * 1.1F * Math.max(0, 1 - Math.abs(far - ring) / 14);
            heat = steps(Math.min(1, heat) * t.lit, 9, x, y);
            return heat <= 0 ? 0 : glow(heat) | alpha(.6F + heat);
        });
    }

    /** the hotter it is around them, the darker the words have to be */
    @Override
    void label(GuiGraphics g, Touch t, Font font, String text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, mix(color, 0x4A1206, t.lit) | 0xFF000000, shadow);
    }

    @Override
    void above(GuiGraphics g, Touch t) {
        g.drawManaged(() -> {
            int embers = 4 + t.w / 18;
            for (int i = 0; i < embers; i++) {
                float life = Mth.frac(t.over * (.6F + .5F * chance(i, 1)) + chance(i, 2));
                int round = (int) (t.over * (.6F + .5F * chance(i, 1)) + chance(i, 2));
                float x = 3 + chance(i, 30 + round) * (t.w - 6);
                if (t.reached(x, 260, 60) < .5F) continue;
                dot(g, x + 2 * Mth.sin(life * 7 + i), 2 - life * 15, 1, mix(0xFFE09A, 0xE2501A, life), t.lit * (1 - life) * Math.min(1, life * 8));
            }
            if (t.pressed < 0 || t.pressed > .7F) return;
            for (int i = 0; i < 46; i++) {
                float angle = Mth.PI * (1.08F + .84F * chance(i, 41)), speed = 70 + 170 * chance(i, 42), lasts = .25F + .4F * chance(i, 43), age = t.pressed;
                if (age > lasts) continue;
                float fades = 1 - age / lasts;
                for (int k = 0; k < 3; k++) {                      // each with a short streak behind it
                    float then = Math.max(0, age - k * .012F);
                    dot(g, t.px + Mth.cos(angle) * speed * then, t.py + Mth.sin(angle) * speed * then + 260 * then * then, k == 0 && i % 3 == 0 ? 2 : 1,
                            mix(0xF05A10, 0xFFE9A0, fades * (1 - k * .35F)), (1 - k * .3F) * Math.min(1, fades * 2));
                }
            }
        });
    }
}
