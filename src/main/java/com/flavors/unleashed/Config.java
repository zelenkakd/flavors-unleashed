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

    public static final ModConfigSpec.DoubleValue TIER_2_DURATION_MULTIPLIER = BUILDER
            .comment("Tier 2 duration multiplier.")
            .translation("flavors_unleashed.configuration.tier2DurationMultiplier")
            .defineInRange("tier2DurationMultiplier", 1.5, 1.0, 5.0);

    public static final ModConfigSpec.DoubleValue TIER_3_DURATION_MULTIPLIER = BUILDER
            .comment("Tier 3 duration multiplier.")
            .translation("flavors_unleashed.configuration.tier3DurationMultiplier")
            .defineInRange("tier3DurationMultiplier", 2.0, 1.0, 10.0);

    public static final ModConfigSpec.IntValue TIER_2_AMPLIFIER_BONUS = BUILDER
            .comment("Tier 2 amplifier bonus for scalable effects.")
            .translation("flavors_unleashed.configuration.tier2AmplifierBonus")
            .defineInRange("tier2AmplifierBonus", 1, 0, 4);

    public static final ModConfigSpec.IntValue TIER_3_AMPLIFIER_BONUS = BUILDER
            .comment("Tier 3 amplifier bonus for scalable effects.")
            .translation("flavors_unleashed.configuration.tier3AmplifierBonus")
            .defineInRange("tier3AmplifierBonus", 2, 0, 4);

    public static final ModConfigSpec.DoubleValue TIER_2_SPICY_DAMAGE_MULTIPLIER = BUILDER
            .comment("Tier 2 spicy damage multiplier.")
            .translation("flavors_unleashed.configuration.tier2SpicyDamageMultiplier")
            .defineInRange("tier2SpicyDamageMultiplier", 1.5, 1.0, 5.0);

    public static final ModConfigSpec.DoubleValue TIER_3_SPICY_DAMAGE_MULTIPLIER = BUILDER
            .comment("Tier 3 spicy damage multiplier.")
            .translation("flavors_unleashed.configuration.tier3SpicyDamageMultiplier")
            .defineInRange("tier3SpicyDamageMultiplier", 2.0, 1.0, 5.0);

    public static final ModConfigSpec.BooleanValue SOUR_ENABLED = BUILDER
            .comment("Enable sour effects.")
            .translation("flavors_unleashed.configuration.sourEnabled")
            .define("sourEnabled", true);

    public static final ModConfigSpec.IntValue SOUR_HASTE_DURATION_SECONDS = BUILDER
            .comment("Haste duration in seconds.")
            .translation("flavors_unleashed.configuration.sourHasteDurationSeconds")
            .defineInRange("sourHasteDurationSeconds", 20, 1, 300);

    public static final ModConfigSpec.IntValue SOUR_HASTE_AMPLIFIER = BUILDER
            .comment("Haste level minus one.")
            .translation("flavors_unleashed.configuration.sourHasteAmplifier")
            .defineInRange("sourHasteAmplifier", 0, 0, 4);

    public static final ModConfigSpec.IntValue SOUR_WEAKNESS_DURATION_SECONDS = BUILDER
            .comment("Weakness duration in seconds. 0 disables Weakness.")
            .translation("flavors_unleashed.configuration.sourWeaknessDurationSeconds")
            .defineInRange("sourWeaknessDurationSeconds", 6, 0, 300);

    public static final ModConfigSpec.IntValue SOUR_WEAKNESS_AMPLIFIER = BUILDER
            .comment("Weakness level minus one. Fixed across tiers.")
            .translation("flavors_unleashed.configuration.sourWeaknessAmplifier")
            .defineInRange("sourWeaknessAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue BITTER_ENABLED = BUILDER
            .comment("Enable bitter cleansing.")
            .translation("flavors_unleashed.configuration.bitterEnabled")
            .define("bitterEnabled", true);

    public static final ModConfigSpec.IntValue BITTER_BASE_EFFECTS_REMOVED = BUILDER
            .comment("Harmful effects removed at Tier 1. Higher tiers remove one additional effect per tier.")
            .translation("flavors_unleashed.configuration.bitterBaseEffectsRemoved")
            .defineInRange("bitterBaseEffectsRemoved", 1, 1, 5);

    public static final ModConfigSpec.BooleanValue UMAMI_ENABLED = BUILDER
            .comment("Enable umami effects.")
            .translation("flavors_unleashed.configuration.umamiEnabled")
            .define("umamiEnabled", true);

    public static final ModConfigSpec.IntValue UMAMI_ABSORPTION_DURATION_SECONDS = BUILDER
            .comment("Absorption duration in seconds.")
            .translation("flavors_unleashed.configuration.umamiAbsorptionDurationSeconds")
            .defineInRange("umamiAbsorptionDurationSeconds", 40, 1, 300);

    public static final ModConfigSpec.IntValue UMAMI_ABSORPTION_AMPLIFIER = BUILDER
            .comment("Absorption level minus one.")
            .translation("flavors_unleashed.configuration.umamiAbsorptionAmplifier")
            .defineInRange("umamiAbsorptionAmplifier", 0, 0, 4);

    public static final ModConfigSpec.BooleanValue FRESH_ENABLED = BUILDER
            .comment("Enable fresh effects.")
            .translation("flavors_unleashed.configuration.freshEnabled")
            .define("freshEnabled", true);

    public static final ModConfigSpec.BooleanValue FRESH_EXTINGUISH_FIRE = BUILDER
            .comment("Extinguish the entity when fresh applies.")
            .translation("flavors_unleashed.configuration.freshExtinguishFire")
            .define("freshExtinguishFire", true);

    public static final ModConfigSpec.IntValue FRESH_FIRE_RESISTANCE_DURATION_SECONDS = BUILDER
            .comment("Fire Resistance duration in seconds.")
            .translation("flavors_unleashed.configuration.freshFireResistanceDurationSeconds")
            .defineInRange("freshFireResistanceDurationSeconds", 15, 1, 300);

    public static final ModConfigSpec.BooleanValue GLOWING_ENABLED = BUILDER
            .comment("Enable glowing effects.")
            .translation("flavors_unleashed.configuration.glowingEnabled")
            .define("glowingEnabled", true);

    public static final ModConfigSpec.IntValue GLOWING_DURATION_SECONDS = BUILDER
            .comment("Glowing duration in seconds.")
            .translation("flavors_unleashed.configuration.glowingDurationSeconds")
            .defineInRange("glowingDurationSeconds", 20, 15, 300);

    public static final ModConfigSpec.BooleanValue CONFLICTS_ENABLED = BUILDER
            .comment("Enable same-item taste conflicts.")
            .translation("flavors_unleashed.configuration.conflictsEnabled")
            .define("conflictsEnabled", true);

    public static final ModConfigSpec.BooleanValue ROTTEN_SUPPRESSES_OTHER_TASTES = BUILDER
            .comment("Rotten or raw tastes suppress all other families.")
            .translation("flavors_unleashed.configuration.rottenSuppressesOtherTastes")
            .define("rottenSuppressesOtherTastes", true);

    public static final ModConfigSpec.BooleanValue SPICY_FRESH_MUTUAL_CANCEL = BUILDER
            .comment("Spicy and fresh cancel each other on the same item.")
            .translation("flavors_unleashed.configuration.spicyFreshMutualCancel")
            .define("spicyFreshMutualCancel", true);

    public static final ModConfigSpec.BooleanValue METALLIC_ENABLED = BUILDER
            .comment("Enable metallic flavor debuffs.")
            .translation("flavors_unleashed.configuration.metallicEnabled")
            .define("metallicEnabled", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
