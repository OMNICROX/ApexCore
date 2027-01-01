package com.omnicrox.apexcore.client.title;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.Nullable;

/** {@code apexcore-client.toml}: which title screen the player wants. */
public final class TitleConfig {

    public enum Style {
        APEX_NIGHT,
        FOUNDRY,
        MINE,
        TERMINAL,
        BLUEPRINT,
        MINECRAFT;

        /** null for Minecraft's own */
        @Nullable
        TitleLook look() {
            return switch (this) {
                case APEX_NIGHT -> TitleLook.APEX_NIGHT;
                case FOUNDRY -> TitleLook.FOUNDRY;
                case MINE -> TitleLook.MINE;
                case TERMINAL -> TitleLook.TERMINAL;
                case BLUEPRINT -> TitleLook.BLUEPRINT;
                case MINECRAFT -> null;
            };
        }

        Component label() {
            return Component.translatable("apexcore.title.style." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<Style> STYLE;
    public static final ForgeConfigSpec.BooleanValue MOVING_PARTS, BUTTON_EFFECTS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("titleScreen");
        STYLE = b
                .comment("The title screen: APEX_NIGHT (a city at night), FOUNDRY (a casting hall), MINE (a cave)",
                        "TERMINAL (a reactor control room) and BLUEPRINT (a drafting table) are the pack's own, MINECRAFT leaves the normal one alone.",
                        "Every one of them has buttons for this.")
                .defineEnum("style", Style.APEX_NIGHT);
        MOVING_PARTS = b
                .comment("Moving parts on the pack's title screen (trains, lights, ingots, the crane). Off = a still picture.")
                .define("movingParts", true);
        BUTTON_EFFECTS = b
                .comment("Each of the pack's title screens has its own effect for a button you point at and for a click (a click plays for about",
                        "a third of a second before the button does its work). Off = plain buttons that react at once.")
                .define("buttonEffects", true);
        b.pop();
        SPEC = b.build();
    }

    private TitleConfig() {}
}
