package com.omnicrox.apexcore.client.title;

import com.omnicrox.apexcore.ApexCore;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * One look of the pack's title screen: a folder of textures, the colors of the text on them, and the scene behind it all.
 *
 * @param effect      what the buttons do when they are pointed at and clicked
 * @param label       text on the panel itself
 * @param labelShadow whether that text has a shadow (dark text on a light panel must not)
 * @param buttons     text on a button: normal, under the mouse, switched off
 * @param shadow      whether button text has a shadow
 * @param icons       tint of the white icons on the small keys
 * @param readout     text on the readout: the small lines, the world's name
 * @param highlight   frame and underline of the "Menu style" keys
 */
record TitleLook(String folder, TitleScene scene, ButtonEffect effect, int label, boolean labelShadow, int[] buttons, boolean shadow, int icons, int[] readout, int highlight) {

    // Dark Mode Everywhere turns text white when red, green and blue are all below 65, so no dark text here is
    private static final int[] PLAIN = { 0xFF96A3B2, 0xFFFFFFFF };

    static final TitleLook APEX_NIGHT = new TitleLook("night", new NightScene(), new NightEffect(), 0xFF96A3B2, true, new int[] { 0xE2E8EE, 0xF0D6A0, 0x6C7682 }, true, 0xFFFFFF, PLAIN, 0xFFF0C478);
    static final TitleLook FOUNDRY = new TitleLook("foundry", new FoundryScene(), new FoundryEffect(), 0xFF3C4650, false, new int[] { 0x243041, 0x7A2E08, 0x7C8791 }, false, 0x38424C, PLAIN, 0xFFE26E24);
    static final TitleLook MINE = new TitleLook("mine", new MineScene(), new MineEffect(), 0xFF424242, false, new int[] { 0xE2E2E2, 0xFFFFA0, 0xA0A0A0 }, true, 0xFFFFFF, PLAIN, 0xFFFFFFFF);
    static final TitleLook TERMINAL = new TitleLook("terminal", new TerminalScene(), new TerminalEffect(), 0xFFB4BCAC, true, new int[] { 0xE2E6DC, 0x9CFFB8, 0x6E7468 }, true, 0xDCE4D6, new int[] { 0xFF54BE80, 0xFFBEFFD6 }, 0xFF9CFFB8);
    static final TitleLook BLUEPRINT = new TitleLook("blueprint", new BlueprintScene(), new BlueprintEffect(), 0xFFAACCF0, true, new int[] { 0xE6F0FA, 0xFFFFFF, 0xC9A65A }, true, 0xE6F4FF, new int[] { 0xFF7FB4EA, 0xFFF0F8FF }, 0xFFFFFFFF);

    static ResourceLocation texture(String name) {
        return new ResourceLocation(ApexCore.MOD_ID, "textures/gui/title/" + name + ".png");
    }

    ResourceLocation own(String name) {
        return texture(folder + "/" + name);
    }
}
