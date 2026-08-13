package com.itemmagnet.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * ModConfig
 * ---------
 * This class defines the settings that show up in the mod's config file
 * (config/itemmagnet-common.toml after the game generates it once).
 *
 * Forge configs work in two steps:
 *   1. We use a "Builder" to describe each setting (name, comment, default
 *      value, min/max range). This produces a "ConfigValue" object for
 *      each setting.
 *   2. Later, other classes read the setting's current value by calling
 *      ".get()" on that ConfigValue (e.g. ENABLED.get()).
 *
 * Because this is a "COMMON" config, it is loaded on the server (and on
 * the integrated server when playing single-player), which matches our
 * requirement that the magnet logic only runs server-side.
 */
public class ModConfig {

    // The Builder collects all our settings definitions.
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // ---------------------------------------------------------------
    // 1) Enable/disable switch for the whole mod
    // ---------------------------------------------------------------
    public static final ForgeConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("If false, the Item Magnet will not pull items even if held.")
            .define("enabled", true);

    // ---------------------------------------------------------------
    // 2) Attraction radius, in blocks. Default is 8 as requested.
    // ---------------------------------------------------------------
    public static final ForgeConfigSpec.DoubleValue ATTRACTION_RADIUS = BUILDER
            .comment("Radius (in blocks) within which dropped items are pulled toward the player.")
            .defineInRange("attractionRadius", 8.0D, 1.0D, 64.0D);

    // ---------------------------------------------------------------
    // 3) Cooldown, measured in ticks (20 ticks = 1 second).
    // This controls how often (in ticks) the magnet re-checks and pulls
    // nearby items, rather than doing it literally every single tick.
    // A cooldown of 0 means "run every tick" (no cooldown).
    // ---------------------------------------------------------------
    public static final ForgeConfigSpec.IntValue COOLDOWN_TICKS = BUILDER
            .comment("Cooldown in ticks between magnet pulses (20 ticks = 1 second). 0 = every tick.")
            .defineInRange("cooldownTicks", 0, 0, 200);

    // ---------------------------------------------------------------
    // 4) Pull strength - how strongly items accelerate toward the player.
    // This is not strictly required, but makes the mod easy to balance.
    // ---------------------------------------------------------------
    public static final ForgeConfigSpec.DoubleValue PULL_STRENGTH = BUILDER
            .comment("How strongly items accelerate toward the player each pulse. Higher = faster pull.")
            .defineInRange("pullStrength", 0.10D, 0.01D, 1.0D);

    // Build the final, immutable spec that gets registered with Forge.
    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
