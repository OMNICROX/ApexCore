package com.omnicrox.apexcore.client.title;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Green Terminal: the button is a small tube that switches on and reads its words. A click runs the line, and the tube goes out. */
final class TerminalEffect extends ButtonEffect {

    private static final int GREEN = 0x9CFFB8, TUBE = 0x05140B, PHOSPHOR = 0x35D672;
    /** after the click: lit up all over until the first, a thin line at the second, gone at the third */
    private static final float FULL = .14F, LINE = .22F, GONE = .31F;

    TerminalEffect() {
        super(.32F, SoundEvents.STONE_BUTTON_CLICK_ON, .7F, .6F);
    }

    @Override
    void under(GuiGraphics g, Touch t) {
        // it opens from its middle line, as a tube does when it warms up
        float opens = smooth(t.over / .12F) * (t.pressed < FULL ? 1 : 0), half = (t.h - 4) / 2F * Math.max(.1F, opens), bar = (t.over * 26) % (t.h + 14) - 7;
        boolean full = t.pressed >= 0 && t.pressed < FULL;
        g.fill(2, 2, t.w - 2, t.h - 2, TUBE | alpha(t.lit * .95F));
        if (t.pressed >= GONE) return;
        field(g, t, 2, (x, y) -> {
            float off = Math.abs(y + .5F - t.h / 2F);
            if (t.pressed >= FULL) {
                float thin = Mth.clamp((t.pressed - FULL) / (LINE - FULL), 0, 1), narrow = Mth.clamp((t.pressed - LINE) / (GONE - LINE), 0, 1);
                boolean in = off <= Math.max(1, (t.h / 2F - 2) * (1 - thin)) && Math.abs(x - t.w / 2F) < (t.w / 2F - 2) * (1 - narrow * narrow) + 1;
                return in ? mix(PHOSPHOR, 0xF0FFF4, thin) | 0xFF000000 : 0;
            }
            if (off > half) return 0;
            if (full) return (y & 1) == 0 ? 0xFF4BE588 : 0xFF35C96C;
            float glow = .1F + .1F * Math.max(0, 1 - Math.abs(y - bar) / 5) + .2F * Math.max(0, 1 - (float) Math.hypot(x - t.px, y - t.py) / 30);
            if ((y & 1) == 0) glow *= .45F;
            return PHOSPHOR | alpha(t.lit * steps(glow * 2, 10, x, y) / 2);
        });
    }

    @Override
    void label(GuiGraphics g, Touch t, Font font, String text, int x, int y, int color, boolean shadow) {
        if (t.pressed >= FULL && t.pressed < seconds + .3F) return;
        if (t.pressed >= 0 && t.pressed < FULL) {
            g.drawString(font, text, x, y, 0xFF06501F, false);
            if (t.textFrom >= 12) g.drawString(font, ">", x - 9, y, 0xFF06501F, false);
            return;
        }
        // a block runs over the words and leaves them green
        int read = Math.min(text.length(), (int) (t.over * 55));
        String done = text.substring(0, read);
        int end = x + font.width(done);
        g.drawString(font, done, x, y, mix(color, GREEN, t.lit) | 0xFF000000, shadow);
        g.drawString(font, text.substring(read), end, y, mix(color, 0x3E8A58, t.lit) | 0xFF000000, shadow);
        if (t.textFrom < 12) return;                                        // no room beside it
        g.drawString(font, ">", x - 9, y, 0x50C880 | alpha(Math.max(.05F, t.lit)), false);
        if (read < text.length()) g.fill(end, y - 1, end + 5, y + 8, GREEN | alpha(t.lit));
        else if (t.over % .9F < .5F) g.fill(end + 2, y + 6, end + 7, y + 8, GREEN | alpha(t.lit));
    }

    @Override
    boolean pushed(Touch t) {
        return false;                                              // glass doesn't give way
    }

    @Override
    void above(GuiGraphics g, Touch t) {
        // brackets that close in on it, and jump back at the click
        int off = Math.round(5 - 4 * smooth(t.over / .15F)) + (t.pressed >= 0 && t.pressed < .3F ? 2 : 0), color = GREEN | alpha(t.lit);
        int left = -off, top = -off, right = t.w + off, bottom = t.h + off;
        g.drawManaged(() -> {
            for (int side = 0; side < 4; side++) {
                int x = side % 2 == 0 ? left : right - 1, y = side < 2 ? top : bottom - 1;
                g.fill(side % 2 == 0 ? x : x - 3, y, side % 2 == 0 ? x + 4 : x + 1, y + 1, color);
                g.fill(x, side < 2 ? y + 1 : y - 3, x + 1, side < 2 ? y + 4 : y, color);
            }
        });
    }
}
