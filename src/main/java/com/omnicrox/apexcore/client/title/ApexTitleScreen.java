package com.omnicrox.apexcore.client.title;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeI18n;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.internal.BrandingControl;
import org.jetbrains.annotations.Nullable;

/**
 * The pack's title screen, in one of the {@link TitleLook}s. It still is a {@link TitleScreen}: Minecraft builds its own buttons and
 * they are only drawn and placed anew, so what they do (and what other mods do to them) stays the same.
 */
public final class ApexTitleScreen extends TitleScreen {

    private static final int PANEL_W = 212, PANEL_H = 184, READOUT_H = 57, LOGO_H = 80, FULL_H = LOGO_H + PANEL_H + 44;
    private static final int SLOT = 22, CELL = SLOT + 2;             // the rack for other mods' buttons
    private static final ResourceLocation LOGO = TitleLook.texture("logo");

    private final TitleLook look;

    private final LastWorld lastWorld = new LastWorld();
    private final Set<GuiEventListener> ours = new HashSet<>();
    private final List<ForeignButton> foreign = new ArrayList<>();
    private int panelX, panelY, panelH, logoY;
    private int rackX, rackY, rackColumns, rackRows, rackPitch, placed, hidden;
    private boolean readout;
    private Button play, realms;

    /** the button that was just clicked, and what it does once its effect has played */
    @Nullable
    private Runnable due;
    private long dueAt;

    /** a widget that draws something over all the others */
    interface Above {
        void renderAbove(GuiGraphics g);
    }

    ApexTitleScreen(TitleLook look) {
        this.look = look;
    }

    @Override
    protected void init() {
        useOwnScale();
        super.init();
        ours.clear();
        foreign.clear();
        Map<String, Button> vanilla = new HashMap<>();
        for (GuiEventListener child : List.copyOf(children())) {
            if (child instanceof Button button && button.getMessage().getContents() instanceof TranslatableContents text) {
                vanilla.put(text.getKey(), button);
            } else if (child instanceof AbstractWidget widget && widget.getMessage() == COPYRIGHT_TEXT) {
                ours.add(child);
            }
        }

        // on a small window the readout goes first
        readout = height >= FULL_H;
        panelH = readout ? PANEL_H : PANEL_H - READOUT_H;
        int free = height - LOGO_H - panelH - 16;
        logoY = Math.max(3, (int) (free * .28F));
        panelY = logoY + LOGO_H + (readout ? 18 : 10);
        panelX = Math.min(30, (width - PANEL_W) / 2);

        int x = panelX + 8, w = PANEL_W - 16, y = panelY + 8;
        play = null;
        if (readout) {
            play = add(new SteelButton(look, x + w - 62, y + 28, 58, 18, Component.empty(), b -> lastWorld.open(this)));
            y += READOUT_H;
        }
        take(vanilla, "menu.singleplayer", x, y, w);
        take(vanilla, "menu.multiplayer", x, y + 23, w);
        take(vanilla, "fml.menu.mods", x, y + 46, w);
        int half = (w - 48) / 2;
        take(vanilla, "menu.options", x, y + 72, half);
        take(vanilla, "menu.quit", x + half + 4, y + 72, half);
        icon(vanilla, "narrator.button.language", "language", x + w - 40, y + 73);
        icon(vanilla, "narrator.button.accessibility", "accessibility", x + w - 18, y + 73);
        // Realms can't run a modded world, but some mods only add their button when they find this one: placeForeignButtons removes it
        realms = vanilla.get("menu.online");
        if (realms != null) {
            realms.visible = false;
            ours.add(realms);
        }

        int row = y + 96;
        int key = x + w + 1 - 25 * TitleConfig.Style.values().length;
        for (TitleConfig.Style style : TitleConfig.Style.values()) {
            add(new SteelButton.StyleKey(look, key, row, style));
            key += 25;
        }

        lastWorld.read(this::updatePlay);
        updatePlay();
    }

    /**
     * Minecraft's automatic GUI scale makes everything as big as it can, which leaves no room for the readout. While this
     * screen is open the scale goes down a step where that helps; {@link #removed} puts it back before the next screen opens.
     */
    private void useOwnScale() {
        Window window = minecraft.getWindow();
        int scale = (int) window.getGuiScale();
        while (scale > 2 && window.getHeight() / scale < FULL_H) scale--;
        if (scale == (int) window.getGuiScale() || window.getHeight() / scale < FULL_H) return;
        window.setGuiScale(scale);
        width = window.getGuiScaledWidth();
        height = window.getGuiScaledHeight();
    }

    @Override
    public void removed() {
        super.removed();
        due = null;
        Window window = minecraft.getWindow();
        window.setGuiScale(window.calculateScale(minecraft.options.guiScale().get(), minecraft.isEnforceUnicode()));
    }

    /** Plays the click before the button does its work. Until then nothing else can be clicked. */
    void press(Touch touch, Runnable action) {
        if (!TitleConfig.BUTTON_EFFECTS.get()) {
            action.run();
        } else if (due == null) {
            touch.press();
            dueAt = Util.getMillis() + (long) (look.effect().seconds * 1000);
            due = action;
        }
    }

    private void work() {
        if (due == null || Util.getMillis() < dueAt) return;
        Runnable action = due;
        due = null;
        // not in the middle of drawing this screen: most of them open another one
        minecraft.tell(() -> {
            if (minecraft.screen == this) action.run();
        });
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return due != null || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return due != null || super.keyPressed(key, scanCode, modifiers);
    }

    private <T extends Button> T add(T button) {
        ours.add(button);
        return addRenderableWidget(button);
    }

    private void take(Map<String, Button> vanilla, String key, int x, int y, int w) {
        Button original = vanilla.get(key);
        if (original == null) return;                              // another mod took it out
        removeWidget(original);
        SteelButton button = add(new SteelButton(look, x, y, w, 20, original.getMessage(), b -> original.onPress()));
        button.active = original.active;
        button.setTooltip(original.getTooltip());
    }

    private void icon(Map<String, Button> vanilla, String key, String icon, int x, int y) {
        Button original = vanilla.get(key);
        if (original == null) return;
        removeWidget(original);
        add(new SteelButton.IconKey(look, x, y, icon, original.getMessage(), b -> original.onPress()));
    }

    private void updatePlay() {
        if (play == null) return;
        play.active = lastWorld.known();
        play.setMessage(Component.translatable(lastWorld.exists() || !lastWorld.known() ? "apexcore.title.continue" : "apexcore.title.new_world"));
    }

    /**
     * Buttons that other mods added were placed around Minecraft's layout, each where its mod thought there was room. Here
     * they all get a place in the rack: one column along the panel's right edge, from its top down and past its bottom if
     * they need it. More than the screen has room for go into several columns as tall as the panel. What is too tall for a
     * slot, or finds no room beside the panel, lines up in the top right corner.
     */
    void placeForeignButtons() {
        if (realms != null) removeWidget(realms);
        realms = null;
        for (GuiEventListener child : List.copyOf(children())) {
            if (!(child instanceof AbstractWidget widget) || ours.contains(child)) continue;
            removeWidget(widget);
            ForeignButton button = new ForeignButton(look, widget);
            if (foreign.stream().anyMatch(button::sameAs)) continue;
            ours.add(button);
            foreign.add(addRenderableWidget(button));
        }
        List<ForeignButton> rack = new ArrayList<>(), corner = new ArrayList<>();
        hidden = 0;
        for (ForeignButton button : foreign) {
            button.visible = button.shown();
            if (!button.visible) hidden++;
            else (button.getHeight() <= SLOT ? rack : corner).add(button);
        }

        int most = (panelH - 14) / CELL;
        rackX = panelX + PANEL_W + 2;
        rackY = panelY;
        rackPitch = CELL;
        rackRows = Math.min(rack.size(), most);
        rackColumns = (rack.size() + most - 1) / most;
        int tall = 14 + rack.size() * SLOT, top = Math.min(panelY, height - 14 - tall);
        if (rackColumns > 1 && top >= panelY - 12) {               // slots without gaps, and a little higher if that saves a column
            rackPitch = SLOT;
            rackRows = rack.size();
            rackColumns = 1;
            rackY = top;
        }
        if (rackX + rackWidth() > width - 4) {
            corner.addAll(rack);
            rack.clear();
            rackRows = rackColumns = 0;
        }
        for (int i = 0; i < rack.size(); i++) {
            ForeignButton button = rack.get(i);
            button.setPosition(slotX(i / rackRows) + (SLOT - button.getWidth()) / 2, slotY(i % rackRows) + (SLOT - button.getHeight()) / 2);
        }

        int right = width - 4, y = 4, rowH = 0;
        for (ForeignButton button : corner) {
            if (right - button.getWidth() < width - 210 && right < width - 4) {
                right = width - 4;
                y += rowH + 2;
                rowH = 0;
            }
            button.setPosition(right - button.getWidth(), y);
            right -= button.getWidth() + 2;
            rowH = Math.max(rowH, button.getHeight());
        }
        placed = children().size();
    }

    private int rackWidth() {
        return 14 + rackColumns * CELL;
    }

    private int rackHeight() {
        return 14 + rackRows * rackPitch;
    }

    private int slotX(int column) {
        return rackX + 8 + column * CELL;
    }

    private int slotY(int row) {
        return rackY + 8 + row * rackPitch;
    }

    private void renderPanel(GuiGraphics g, int x, int y, int w, int h) {
        for (int i = 4; i > 0; i--) g.fill(x - i, y - i + 2, x + w + i, y + h + i + 2, 0x1C020306);
        SteelButton.frame(g, look.own("panel"), x, y, w, h, 256, 8);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // a mod added its button later than the others, or one switched itself off or on
        if (children().size() != placed || foreign.stream().filter(button -> !button.shown()).count() != hidden) placeForeignButtons();
        look.scene().render(g, Util.getMillis(), TitleConfig.MOVING_PARTS.get());
        RenderSystem.enableBlend();
        // the texture has 8 px of soft shadow on every side
        g.blit(LOGO, panelX - 8, logoY - 8, PANEL_W + 16, 96, 0, 0, 912, 385, 912, 385);

        renderPanel(g, panelX, panelY, PANEL_W, panelH);
        if (look == TitleLook.BLUEPRINT) {                         // it is paper, so two strips of tape hold it
            g.blit(look.own("tape"), panelX - 3, panelY - 3, 0, 0, 12, 12, 24, 12);
            g.blit(look.own("tape"), panelX + PANEL_W - 9, panelY - 3, 12, 0, 12, 12, 24, 12);
        }
        if (rackRows > 0) {
            renderPanel(g, rackX, rackY, rackWidth(), rackHeight());
            for (int row = 0; row < rackRows; row++) {
                for (int column = 0; column < rackColumns; column++) {
                    SteelButton.frame(g, look.own("glass"), slotX(column), slotY(row), SLOT, SLOT, 32, 3);
                }
            }
        }
        if (readout) renderReadout(g, panelX + 8, panelY + 8, PANEL_W - 16, 50);
        g.drawString(font, Component.translatable("apexcore.title.style"), panelX + 9, panelY + panelH - 20, look.label(), look.labelShadow());

        String versions = "Minecraft " + SharedConstants.getCurrentVersion().getName();
        String mods = "  " + ForgeI18n.parseMessage("fml.menu.loadingmods", ModList.get().size());
        // a narrow window has no room for it beside the copyright line
        if (font.width(versions + mods) + font.width(COPYRIGHT_TEXT) + 12 <= width) versions += mods;
        g.drawString(font, versions, 2, height - 10, look.readout()[0]);
        for (Renderable widget : renderables) widget.render(g, mouseX, mouseY, partialTick);
        for (Renderable widget : renderables) if (widget instanceof Above above) above.renderAbove(g);
        work();
        if (mouseY >= height - 12 && mouseX < font.width(versions) + 4) {
            // what Forge and other mods write into the corner of Minecraft's own screen
            List<Component> lines = new ArrayList<>();
            BrandingControl.forEachLine(true, false, (index, line) -> lines.add(Component.literal(line)));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    private void renderReadout(GuiGraphics g, int x, int y, int w, int h) {
        SteelButton.frame(g, look.own("glass"), x, y, w, h, 32, 3);
        for (int dx = 0; dx < w - 2; dx += 188) g.blit(look.own("backdrop"), x + 1 + dx, y + 1, 0, 92 - h + 2, Math.min(188, w - 2 - dx), h - 2, 188, 92);
        if (!lastWorld.known()) return;
        if (lastWorld.exists()) {
            g.drawString(font, Component.translatable("apexcore.title.welcome_back"), x + 6, y + 6, look.readout()[0]);
            String name = lastWorld.name();
            if (font.width(name) > w - 12) name = font.plainSubstrByWidth(name, w - 12 - font.width("...")) + "...";
            g.drawString(font, name, x + 6, y + 18, look.readout()[1]);
            g.drawString(font, lastWorld.played(), x + 6, y + 36, look.readout()[0]);
        } else {
            g.drawString(font, Component.translatable("apexcore.title.welcome"), x + 6, y + 6, look.readout()[0]);
            g.drawString(font, Component.translatable("apexcore.title.no_world"), x + 6, y + 18, look.readout()[1]);
        }
    }
}
