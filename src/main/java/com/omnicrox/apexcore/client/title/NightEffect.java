package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;

/** Apex Night: the city from the picture rises around the words ({@link Skyline}) and wakes up window by window. A click sends a shooting star over it. */
final class NightEffect extends ButtonEffect {

    NightEffect() {
        super(.3F, SoundEvents.AMETHYST_BLOCK_CHIME, 1.3F, .9F);
    }

    @Override
    void under(GuiGraphics g, Touch t) {
        float lit = t.lit, star = t.pressed < 0 ? 0 : smooth(1 - Math.abs(t.pressed - .16F) / .2F);
        // night falls on the button, with the town's light over the roofs and moonlight where the pointer is
        field(g, t, 2, (x, y) -> {
            float dark = lit * t.reached(x, 520, 60), low = y / (float) t.h;
            float moon = steps((1 - (float) Math.hypot(x - t.px, (y - t.py) * 1.3F) / 34) * .8F, 4, x, y) * .3F;
            float town = steps(low * low * .9F - .1F, 5, x, y) * .55F;
            return mix(mix(0x0A1122, 0x4A3A78, town), 0xA9C2E6, moon) | alpha(dark * .86F);
        });
        g.drawManaged(() -> new Skyline(t).draw(g, star));
    }

    @Override
    void above(GuiGraphics g, Touch t) {
        if (t.lit > 0) g.drawManaged(() -> new Skyline(t).clouds(g));
        if (t.pressed < 0 || t.pressed > .5F) return;
        float way = t.pressed / .26F, reach = t.w + 24;
        g.drawManaged(() -> {
            int tail = Math.min(56, 16 + t.w / 3);
            for (int k = tail; k >= 0; k--) {
                float x = -12 + way * reach - k, y = -5 + (x + 12) / reach * (t.h * .55F);
                if (x < -12 || x > t.w + 12) continue;
                float glow = 1 - k / (float) tail;
                dot(g, x, y, 1, mix(0x8E6CFF, 0xFFFFFF, glow), glow * glow);
                if (k < tail / 3) dot(g, x, y + 1, 1, 0xB9A6FF, glow * .6F);
            }
            float x = -12 + way * reach, y = -5 + way * t.h * .55F;
            if (x < t.w + 12) {
                for (int d = -3; d <= 3; d++) {
                    dot(g, x + d, y, 1, 0xFFFFFF, 1 - Math.abs(d) * .26F);
                    dot(g, x, y + d, 1, 0xFFFFFF, 1 - Math.abs(d) * .26F);
                }
            }
            // dust that sinks out of its tail
            for (int i = 0; i < 14; i++) {
                float at = chance(i, 21), age = t.pressed - at * .26F;
                if (age < 0 || age > .3F) continue;
                dot(g, -12 + at * reach, -5 + at * t.h * .55F + 2 + age * (20 + 30 * chance(i, 22)), 1, i % 3 == 0 ? 0xC79CFF : 0xFFFFFF, 1 - age / .3F);
            }
        });
    }
}
