package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Mine: the pointer is a lantern, and there is ore in the stone. A click mines the button. */
final class MineEffect extends ButtonEffect {

    /** light, middle and dark tone: diamond, gold, redstone, lapis, emerald */
    private static final int[][] ORES = { { 0xD5FFF6, 0x5DECF5, 0x1C919A }, { 0xFFFFB5, 0xFCEE4B, 0xC7821B }, { 0xFFA0A0, 0xFF2020, 0x8E0A0A },
            { 0x7DA8F8, 0x345EC3, 0x1C3A8A }, { 0xD9FFEB, 0x17DD62, 0x0B7A3A } };
    private static final String[] VEIN = { ".110..2", "1021.21", ".12.101", "2..1021", ".01..12", "121...." };
    private static final int STONE = 0x8A8A8A;

    MineEffect() {
        super(.3F, SoundEvents.STONE_BREAK, .9F, .9F);
    }

    @Override
    void under(GuiGraphics g, Touch t) {
        float flicker = 1 + .05F * Mth.sin(t.over * 9) + .04F * Mth.sin(t.over * 23), reach = 58 * flicker;
        field(g, t, 1, (x, y) -> {
            float light = 1 - (float) Math.hypot(x - t.px, (y - t.py) * 1.2F) / reach;
            if (light > .2F) {
                light = steps(light * t.lit, 5, x, y);
                return light <= 0 ? 0 : 0xFFB24A | alpha(light * .34F);
            }
            return alpha(steps((.2F - light) * t.lit, 4, x, y) * .55F);
        });
        g.drawManaged(() -> {
            for (int slot = 0; slot * 15 + 6 < t.w - 4; slot++) {
                int x = 3 + slot * 15 + (int) (chance(slot, t.w) * 7), y = 2 + (int) (chance(slot, 5) * (t.h - 9));
                if (x + 7 > t.w - 2 || x + 7 > t.textFrom - 2 && x < t.textTo + 2) continue;
                float light = t.lit * Mth.clamp(1.25F - Math.abs(x + 3 - t.px) / reach, .3F, 1);
                int[] ore = ORES[(int) (chance(slot, 6 + t.w) * ORES.length)];
                for (int row = 0; row < 6; row++) {
                    for (int column = 0; column < 7; column++) {
                        char tone = VEIN[row].charAt(slot % 2 == 0 ? column : 6 - column);
                        if (tone != '.') dot(g, x + column, y + row, 1, mix(0x202020, ore[tone - '0'], .35F + light * .65F), light * 1.3F);
                    }
                }
                float glint = 1 - Math.abs(Mth.frac(t.over * .6F + chance(slot, 8)) - .5F) * 9;
                if (glint > 0 && light > .5F) {
                    for (int d = -2; d <= 2; d++) {
                        dot(g, x + 3 + d, y + 2, 1, 0xFFFFFF, glint * t.lit * (1 - Math.abs(d) * .35F));
                        dot(g, x + 3, y + 2 + d, 1, 0xFFFFFF, glint * t.lit * (1 - Math.abs(d) * .35F));
                    }
                }
            }
        });
        if (t.pressed >= 0 && t.pressed < seconds + .15F) cracks(g, t);
    }

    /** The game's own cracks, block by block; they run out from the block that was hit. */
    private void cracks(GuiGraphics g, Touch t) {
        RenderSystem.enableBlend();
        for (int x = 1; x < t.w - 1; x += 16) {
            float far = Math.max(0, Math.abs(x + 8 - t.px) - 8) / Math.max(60, t.w);
            int stage = Math.min(9, (int) ((t.pressed / seconds * 1.6F - far) * 9));
            if (stage < 0) continue;
            ResourceLocation cracks = new ResourceLocation("textures/block/destroy_stage_" + stage + ".png");
            // a different corner of the picture for each, or one sees that they are all the same
            int u = (int) (chance(x, 57) * 16), v = (int) (chance(x, 58) * 16);
            for (int y = 1; y < t.h - 1; y += 16) g.blit(cracks, x, y, u, v, Math.min(16, t.w - 1 - x), Math.min(16, t.h - 1 - y), 16, 16);
        }
    }

    @Override
    void above(GuiGraphics g, Touch t) {
        if (t.pressed < 0) return;
        g.drawManaged(() -> {
            for (int i = 0; i < 44; i++) {
                float starts = i < 22 ? 0 : chance(i, 50) * .2F, age = t.pressed - starts, lasts = .3F + .35F * chance(i, 51);
                if (age < 0 || age > lasts) continue;
                float angle = Mth.PI * (1.1F + .8F * chance(i, 52)), speed = 45 + 95 * chance(i, 53);
                float x = i < 22 ? t.px : chance(i, 54) * t.w, y = i < 22 ? t.py : 3;
                int color = i % 4 == 0 ? ORES[i / 4 % ORES.length][1] : mix(0x4A4A4A, STONE, chance(i, 55));
                dot(g, x + Mth.cos(angle) * speed * age, y + Mth.sin(angle) * speed * age + 230 * age * age, i % 3 == 0 ? 1 : i % 7 == 0 ? 3 : 2, color, Math.min(1, (1 - age / lasts) * 3));
            }
        });
    }
}
