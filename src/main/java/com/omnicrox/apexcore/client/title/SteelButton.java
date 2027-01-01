package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** A button in one of the {@link TitleLook}s. */
class SteelButton extends Button implements ApexTitleScreen.Above {

    protected final TitleLook look;
    private final Touch touch = new Touch();

    SteelButton(TitleLook look, int x, int y, int width, int height, Component label, OnPress onPress) {
        super(x, y, width, height, label, onPress, DEFAULT_NARRATION);
        this.look = look;
    }

    /** Draws a frame of any size from a small square texture: corners as they are, edges and middle repeated. */
    static void frame(GuiGraphics g, ResourceLocation texture, int x, int y, int w, int h, int size, int border) {
        int middle = size - 2 * border;
        for (int row = 0; row < 3; row++) {
            int v = row == 0 ? 0 : row == 1 ? border : size - border, top = row == 0 ? y : row == 1 ? y + border : y + h - border;
            int tileH = row == 1 ? middle : border, height = row == 1 ? h - 2 * border : border;
            for (int column = 0; column < 3; column++) {
                int u = column == 0 ? 0 : column == 1 ? border : size - border;
                int left = column == 0 ? x : column == 1 ? x + border : x + w - border;
                int tileW = column == 1 ? middle : border, width = column == 1 ? w - 2 * border : border;
                for (int dy = 0; dy < height; dy += tileH) {
                    for (int dx = 0; dx < width; dx += tileW) {
                        g.blit(texture, left + dx, top + dy, u, v, Math.min(tileW, width - dx), Math.min(tileH, height - dy), size, size);
                    }
                }
            }
        }
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        ButtonEffect effect = look.effect();
        if (!TitleConfig.BUTTON_EFFECTS.get()) {
            frame(g, look.own(active ? Touch.pointed(this, isHovered()) ? "button_over" : "button" : "button_disabled"), getX(), getY(), width, height, 18, 4);
            renderFace(g);
            return;
        }
        int room = Math.min(width - 8, contentWidth());
        touch.textFrom = (width - room) / 2;
        touch.textTo = touch.textFrom + room;
        touch.update(this, mouseX, mouseY, Touch.pointed(this, isHovered()));
        frame(g, look.own(active ? "button" : "button_disabled"), getX(), getY(), width, height, 18, 4);
        if (touch.lit > 0) {
            g.setColor(1, 1, 1, touch.lit);
            frame(g, look.own("button_over"), getX(), getY(), width, height, 18, 4);
            g.setColor(1, 1, 1, 1);
        }
        g.pose().pushPose();
        g.pose().translate(getX(), getY(), 0);
        if (touch.busy()) effect.under(g, touch);
        g.pose().popPose();
        RenderSystem.enableBlend();
        g.pose().pushPose();
        if (effect.pushed(touch)) g.pose().translate(0, 1, 0);
        renderFace(g);
        g.pose().popPose();
    }

    /** After all the buttons, so that sparks fly over the next one instead of behind it. */
    @Override
    public void renderAbove(GuiGraphics g) {
        if (!visible || !touch.busy()) return;
        g.pose().pushPose();
        g.pose().translate(getX(), getY(), 0);
        look.effect().above(g, touch);
        g.pose().popPose();
    }

    @Override
    public void onPress() {
        if (Minecraft.getInstance().screen instanceof ApexTitleScreen screen) screen.press(touch, super::onPress);
        else super.onPress();
    }

    @Override
    public void playDownSound(SoundManager sounds) {
        if (!TitleConfig.BUTTON_EFFECTS.get()) super.playDownSound(sounds);
        else sounds.play(SimpleSoundInstance.forUI(look.effect().sound, look.effect().pitch, look.effect().volume));
    }

    /** how wide the words or the picture are */
    protected int contentWidth() {
        return Minecraft.getInstance().font.width(getMessage());
    }

    protected void renderFace(GuiGraphics g) {
        Font font = Minecraft.getInstance().font;
        int color = look.buttons()[active ? Touch.pointed(this, isHovered()) ? 1 : 0 : 2] | Mth.ceil(alpha * 255) << 24, room = width - 8;
        if (touch.busy() && font.width(getMessage()) <= room) {
            String text = getMessage().getString();
            color = ButtonEffect.mix(look.buttons()[active ? 0 : 2], look.buttons()[1], touch.lit) | 0xFF000000;
            look.effect().label(g, touch, font, text, getX() + (width - font.width(getMessage())) / 2, getY() + (height - 8) / 2, color, look.shadow());
            return;
        }
        if (look.shadow()) {
            renderScrollingString(g, font, 4, color);
            return;
        }
        // Minecraft's own method always draws a shadow
        FormattedCharSequence text = font.width(getMessage()) <= room ? getMessage().getVisualOrderText()
                : Language.getInstance().getVisualOrder(FormattedText.composite(font.substrByWidth(getMessage(), room - font.width("...")), FormattedText.of("...")));
        g.drawString(font, text, getX() + (width - font.width(text)) / 2, getY() + (height - 8) / 2, color, false);
    }

    /** A small key with a picture (12 x 12) instead of words; the words are its tooltip. */
    static final class IconKey extends SteelButton {

        private final ResourceLocation icon;

        IconKey(TitleLook look, int x, int y, String icon, Component label, OnPress onPress) {
            super(look, x, y, 18, 18, label, onPress);
            this.icon = TitleLook.texture(icon);
            setTooltip(Tooltip.create(label));
        }

        @Override
        protected int contentWidth() {
            return 10;
        }

        @Override
        protected void renderFace(GuiGraphics g) {
            int tint = look.icons();
            g.setColor((tint >> 16 & 255) / 255F, (tint >> 8 & 255) / 255F, (tint & 255) / 255F, 1);
            g.blit(icon, getX() + 3, getY() + 3, 0, 0, 12, 12, 12, 12);
            g.setColor(1, 1, 1, 1);
        }
    }

    /** Picks a title screen: a small picture for each of ours, a grass block for Minecraft's. */
    static final class StyleKey extends Button implements ApexTitleScreen.Above {

        private final TitleConfig.Style style;
        @Nullable
        private final TitleLook on;
        private final Touch touch = new Touch();
        private final int highlight;
        private final boolean chosen;

        /** @param on the look of the screen this key is on, null on Minecraft's own */
        StyleKey(@Nullable TitleLook on, int x, int y, TitleConfig.Style style) {
            super(x, y, 24, 16, style.label(), b -> TitleScreenEvents.choose(style),
                    message -> CommonComponents.joinForNarration(Component.translatable("apexcore.title.style"), message.get()));
            this.style = style;
            this.on = on;
            highlight = (on == null ? TitleLook.APEX_NIGHT : on).highlight();
            chosen = on == style.look();
            setTooltip(Tooltip.create(style.label()));
        }

        @Override
        public void onPress() {
            if (chosen) return;
            if (Minecraft.getInstance().screen instanceof ApexTitleScreen screen) screen.press(touch, super::onPress);
            else super.onPress();
        }

        @Override
        public void playDownSound(SoundManager sounds) {
            if (on == null || chosen || !TitleConfig.BUTTON_EFFECTS.get()) super.playDownSound(sounds);
            else sounds.play(SimpleSoundInstance.forUI(on.effect().sound, on.effect().pitch, on.effect().volume));
        }

        @Override
        public void renderAbove(GuiGraphics g) {
            if (on == null || !touch.busy()) return;
            g.pose().pushPose();
            g.pose().translate(getX(), getY(), 0);
            on.effect().above(g, touch);
            g.pose().popPose();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY();
            if (on != null && TitleConfig.BUTTON_EFFECTS.get()) touch.update(this, mouseX, mouseY, Touch.pointed(this, isHovered()));
            g.fill(x, y, x + width, y + height, isHoveredOrFocused() ? highlight : 0xFF0A0C11);
            if (style.look() == null) {
                g.fillGradient(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF7FA6E8, 0xFFB4CCF2);
                g.pose().pushPose();
                g.pose().translate(x + 6, y + 2, 0);
                g.pose().scale(.75F, .75F, .75F);
                g.renderItem(new ItemStack(Items.GRASS_BLOCK), 0, 0);
                g.pose().popPose();
            } else {
                g.blit(style.look().own("style"), x + 1, y + 1, 0, 0, 22, 14, 22, 14);
            }
            if (chosen) g.fill(x + 3, y + height + 1, x + width - 3, y + height + 2, highlight);
        }
    }
}
