package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Another mod's button, shown somewhere else than where that mod wants it. Moving the button itself isn't enough: some set
 * their position again in every frame. So it stays where it is, is drawn shifted, and gets shifted clicks. A wide button
 * with words becomes a small key with their first letters; the words are its tooltip.
 */
final class ForeignButton extends AbstractWidget implements ApexTitleScreen.Above {

    private static final int KEY = 20;

    final AbstractWidget original;
    private final TitleLook look;
    private final String letters;
    private final Touch touch = new Touch();
    @Nullable
    private final Field enabled;

    ForeignButton(TitleLook look, AbstractWidget original) {
        super(original.getX(), original.getY(), original.getWidth(), original.getHeight(), original.getMessage());
        this.look = look;
        this.original = original;
        letters = width > KEY ? letters(getMessage().getString()) : "";
        if (shortened()) {
            width = height = KEY;
            setTooltip(Tooltip.create(getMessage()));
        }
        enabled = enabledField(original);
    }

    /** The Aether's buttons switch themselves off without telling: they just don't draw anything then. */
    @Nullable
    private static Field enabledField(AbstractWidget widget) {
        if (!widget.getClass().getName().startsWith("com.aetherteam.")) return null;
        try {
            Field field = widget.getClass().getField("enabled");
            return field.getType() == boolean.class ? field : null;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static String letters(String words) {
        StringBuilder letters = new StringBuilder();
        for (String word : words.trim().split("\\s+")) {
            if (!word.isEmpty() && letters.length() < 2) letters.appendCodePoint(Character.toUpperCase(word.codePointAt(0)));
        }
        return letters.toString();
    }

    private boolean shortened() {
        return !letters.isEmpty();
    }

    boolean shown() {
        if (!original.visible) return false;
        try {
            return enabled == null || enabled.getBoolean(original);
        } catch (IllegalAccessException e) {
            return true;
        }
    }

    /** the same button once more: some mods add theirs both before and after the screen is built */
    boolean sameAs(ForeignButton other) {
        AbstractWidget a = original, b = other.original;
        return a.getClass() == b.getClass() && a.getWidth() == b.getWidth() && a.getMessage().equals(b.getMessage())
                && (!a.getMessage().getString().isBlank() || a.getX() == b.getX() && a.getY() == b.getY());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        active = original.active;
        if (TitleConfig.BUTTON_EFFECTS.get()) {
            int words = shortened() ? Minecraft.getInstance().font.width(letters) : width - 6;
            touch.textFrom = (width - words) / 2;
            touch.textTo = touch.textFrom + words;
            touch.update(this, mouseX, mouseY, Touch.pointed(this, isMouseOver(mouseX, mouseY)));
        }
        if (shortened()) {
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }
        int dx = getX() - original.getX(), dy = getY() - original.getY();
        g.pose().pushPose();
        g.pose().translate(dx, dy, 0);
        original.render(g, mouseX - dx, mouseY - dy, partialTick);
        g.pose().popPose();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        SteelButton.frame(g, look.own(active ? Touch.pointed(this, isHovered()) ? "button_over" : "button" : "button_disabled"), getX(), getY(), width, height, 18, 4);
        if (touch.busy()) {
            g.pose().pushPose();
            g.pose().translate(getX(), getY(), 0);
            look.effect().under(g, touch);
            g.pose().popPose();
            RenderSystem.enableBlend();
        }
        Font font = Minecraft.getInstance().font;
        int color = look.buttons()[active ? Touch.pointed(this, isHovered()) ? 1 : 0 : 2] | 0xFF000000;
        int x = getX() + (width - font.width(letters) + 1) / 2, y = getY() + (height - 8) / 2 + (look.effect().pushed(touch) ? 1 : 0);
        if (touch.busy()) look.effect().label(g, touch, font, letters, x, y, color, look.shadow());
        else g.drawString(font, letters, x, y, color, look.shadow());
    }

    @Override
    public void renderAbove(GuiGraphics g) {
        if (!visible || !touch.busy()) return;
        g.pose().pushPose();
        g.pose().translate(getX(), getY(), 0);
        look.effect().above(g, touch);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!isMouseOver(x, y)) return false;
        if (button == 0 && TitleConfig.BUTTON_EFFECTS.get() && Minecraft.getInstance().screen instanceof ApexTitleScreen screen) {
            screen.press(touch, () -> pass(x, y, button));
            return true;
        }
        return pass(x, y, button);
    }

    private boolean pass(double x, double y, int button) {
        return shortened() ? original.mouseClicked(original.getX() + 2, original.getY() + 2, button)
                : original.mouseClicked(x - getX() + original.getX(), y - getY() + original.getY(), button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return original.mouseReleased(x - getX() + original.getX(), y - getY() + original.getY(), button);
    }

    @Override
    public boolean isMouseOver(double x, double y) {
        return shown() && active && x >= getX() && y >= getY() && x < getX() + width && y < getY() + height;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return original.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        original.setFocused(focused);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        original.updateNarration(output);
    }
}
