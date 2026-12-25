package com.flavors.unleashed;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SHOW_TASTE_TOOLTIPS = BUILDER
            .comment("Show enabled taste categories in item tooltips.")
            .translation("flavors_unleashed.configuration.showTasteTooltips")
            .define("showTasteTooltips", true);

    public static final ModConfigSpec.BooleanValue SPICY_ENABLED = BUILDER
            .comment("Enable spicy effects.")
            .translation("flavors_unleashed.configuration.spicyEnabled")
            .define("spicyEnabled", true);

    public static final ModConfigSpec.DoubleValue SPICY_DAMAGE_AMOUNT = BUILDER
            .comment("Spicy damage in health points. 1 is half a heart.")
            .translation("flavors_unleashed.configuration.spicyDamageAmount")
            .defineInRange("spicyDamageAmount", 1.0, 0.0, 20.0);

    public static final ModConfigSpec.BooleanValue SPICY_DAMAGE_NON_LETHAL = BUILDER
            .comment("Limit spicy damage to leave at least one health point.")
            .translation("flavors_unleashed.configuration.spicyDamageNonLethal")
            .define("spicyDamageNonLethal", true);

    public static final ModConfigSpec.IntValue SPICY_SPEED_DURATION_SECONDS = BUILDER
            .comment("Speed duration in seconds.")
            .translation("flavors_unleashed.configuration.spicySpeedDurationSeconds")
            .defineInRange("spicySpeedDurationSeconds", 15, 1, 300);

    public static final ModConfigSpec.IntValue SPICY_SPEED_AMPLIFIER = BUILDER
            .comment("Speed level minus one.")
            .translation("flavors_unleashed.configuration.spicySpeedAmplifier")
            .defineInRange("spicySpeedAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue SEAFOOD_ENABLED = BUILDER
            .comment("Enable seafood effects.")
            .translation("flavors_unleashed.configuration.seafoodEnabled")
            .define("seafoodEnabled", true);

    public static final ModConfigSpec.IntValue SEAFOOD_WATER_BREATHING_DURATION_SECONDS = BUILDER
            .comment("Water Breathing duration in seconds.")
            .translation("flavors_unleashed.configuration.seafoodWaterBreathingDurationSeconds")
            .defineInRange("seafoodWaterBreathingDurationSeconds", 30, 1, 300);

    public static final ModConfigSpec.IntValue SEAFOOD_WATER_BREATHING_AMPLIFIER = BUILDER
            .comment("Water Breathing level minus one.")
            .translation("flavors_unleashed.configuration.seafoodWaterBreathingAmplifier")
            .defineInRange("seafoodWaterBreathingAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue SALTY_ENABLED = BUILDER
            .comment("Enable salty effects.")
            .translation("flavors_unleashed.configuration.saltyEnabled")
            .define("saltyEnabled", true);

    public static final ModConfigSpec.IntValue SALTY_SATURATION_DURATION_SECONDS = BUILDER
            .comment("Saturation duration in seconds. Saturation applies every tick, so short durations avoid prolonged refilling.")
            .translation("flavors_unleashed.configuration.saltySaturationDurationSeconds")
            .defineInRange("saltySaturationDurationSeconds", 2, 1, 300);

    public static final ModConfigSpec.IntValue SALTY_SATURATION_AMPLIFIER = BUILDER
            .comment("Saturation level minus one.")
            .translation("flavors_unleashed.configuration.saltySaturationAmplifier")
            .defineInRange("saltySaturationAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue SWEET_ENABLED = BUILDER
            .comment("Enable sweet effects.")
            .translation("flavors_unleashed.configuration.sweetEnabled")
            .define("sweetEnabled", true);

    public static final ModConfigSpec.IntValue SWEET_REGENERATION_DURATION_SECONDS = BUILDER
            .comment("Regeneration duration in seconds.")
            .translation("flavors_unleashed.configuration.sweetRegenerationDurationSeconds")
            .defineInRange("sweetRegenerationDurationSeconds", 10, 1, 300);

    public static final ModConfigSpec.IntValue SWEET_REGENERATION_AMPLIFIER = BUILDER
            .comment("Regeneration level minus one.")
            .translation("flavors_unleashed.configuration.sweetRegenerationAmplifier")
            .defineInRange("sweetRegenerationAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue ROTTEN_RAW_ENABLED = BUILDER
            .comment("Enable rotten and raw food effects.")
            .translation("flavors_unleashed.configuration.rottenRawEnabled")
            .define("rottenRawEnabled", true);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_1_NAUSEA_SECONDS = BUILDER
            .comment("Tier 1 Nausea duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw1NauseaSeconds")
            .defineInRange("rottenRaw1NauseaSeconds", 15, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_1_HUNGER_SECONDS = BUILDER
            .comment("Tier 1 Hunger duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw1HungerSeconds")
            .defineInRange("rottenRaw1HungerSeconds", 60, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_1_HUNGER_AMPLIFIER = BUILDER
            .comment("Tier 1 Hunger level minus one.")
            .translation("flavors_unleashed.configuration.rottenRaw1HungerAmplifier")
            .defineInRange("rottenRaw1HungerAmplifier", 0, 0, 4);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_2_NAUSEA_SECONDS = BUILDER
            .comment("Tier 2 Nausea duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw2NauseaSeconds")
            .defineInRange("rottenRaw2NauseaSeconds", 30, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_2_HUNGER_SECONDS = BUILDER
            .comment("Tier 2 Hunger duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw2HungerSeconds")
            .defineInRange("rottenRaw2HungerSeconds", 120, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_2_HUNGER_AMPLIFIER = BUILDER
            .comment("Tier 2 Hunger level minus one.")
            .translation("flavors_unleashed.configuration.rottenRaw2HungerAmplifier")
            .defineInRange("rottenRaw2HungerAmplifier", 0, 0, 4);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_3_NAUSEA_SECONDS = BUILDER
            .comment("Tier 3 Nausea duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw3NauseaSeconds")
            .defineInRange("rottenRaw3NauseaSeconds", 30, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_3_HUNGER_SECONDS = BUILDER
            .comment("Tier 3 Hunger duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw3HungerSeconds")
            .defineInRange("rottenRaw3HungerSeconds", 120, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_3_HUNGER_AMPLIFIER = BUILDER
            .comment("Tier 3 Hunger level minus one.")
            .translation("flavors_unleashed.configuration.rottenRaw3HungerAmplifier")
            .defineInRange("rottenRaw3HungerAmplifier", 0, 0, 4);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_3_POISON_SECONDS = BUILDER
            .comment("Tier 3 Poison duration in seconds.")
            .translation("flavors_unleashed.configuration.rottenRaw3PoisonSeconds")
            .defineInRange("rottenRaw3PoisonSeconds", 15, 1, 600);

    public static final ModConfigSpec.IntValue ROTTEN_RAW_3_POISON_AMPLIFIER = BUILDER
            .comment("Tier 3 Poison level minus one.")
            .translation("flavors_unleashed.configuration.rottenRaw3PoisonAmplifier")
            .defineInRange("rottenRaw3PoisonAmplifier", 0, 0, 4);

    public static final ModConfigSpec SPEC = BUILDER.build();
}