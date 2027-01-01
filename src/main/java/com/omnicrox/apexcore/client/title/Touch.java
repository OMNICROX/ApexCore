package com.omnicrox.apexcore.client.title;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Mth;

/** What the pointer does to one button right now. Everything a {@link ButtonEffect} draws follows from these numbers. */
final class Touch {

    /** the button's place and size */
    int x, y, w, h;
    /** where the pointer is and where it came in, counted from the button's corner; the middle for the keyboard */
    float px, py, fromX, fromY;
    /** 0 = left alone, 1 = pointed at, with a short way between them */
    float lit;
    /** seconds since the pointer came, and since the click (-1 = not clicked) */
    float over, pressed = -1;
    /** what stands on the button, left and right end; effects keep out of there */
    int textFrom, textTo;

    private long last;
    private boolean on;

    void update(AbstractWidget button, int mouseX, int mouseY, boolean pointed) {
        long now = Util.getMillis();
        float passed = last == 0 ? 0 : Math.min((now - last) / 1000F, .1F);
        last = now;
        x = button.getX();
        y = button.getY();
        w = button.getWidth();
        h = button.getHeight();
        if (pressed >= 0 && (pressed += passed) > 1.2F) pressed = -1;
        boolean inside = mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
        if (pointed || pressed >= 0 && pressed < .5F) {
            if (!on) {
                over = 0;
                fromX = inside ? mouseX - x : w / 2F;
                fromY = inside ? mouseY - y : h / 2F;
                px = fromX;
                py = fromY;
            }
            float follow = Math.min(1, passed * 18);
            if (inside && pressed < 0) {
                px += (mouseX - x - px) * follow;
                py += (mouseY - y - py) * follow;
            }
            on = true;
            lit = Math.min(1, lit + passed * 9);
        } else {
            on = false;
            lit = Math.max(0, lit - passed * 5);
        }
        over += passed;
    }

    /** Under the mouse, or picked with the keyboard. A click picks a button too, but it mustn't stay lit after the mouse has left. */
    static boolean pointed(AbstractWidget button, boolean under) {
        return button.active && (under || button.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
    }

    void press() {
        pressed = 0;
    }

    /** still something to draw? */
    boolean busy() {
        return lit > 0 || pressed >= 0;
    }

    /** how far something that runs out from where the pointer came in has got at a spot, 0 to 1 */
    float reached(float at, float speed, float soft) {
        return Mth.clamp((over * speed - Math.abs(at - fromX)) / soft, 0, 1);
    }
}
