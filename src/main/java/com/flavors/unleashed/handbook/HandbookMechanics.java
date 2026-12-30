package com.flavors.unleashed.handbook;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.flavor.FlavorScale;
import com.flavors.unleashed.tag.TasteFamily;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public final class HandbookMechanics {
    public enum Kind { EFFECT, DAMAGE, CLEANSE, EXTINGUISH }
    public record Line(Kind kind, ResourceLocation effect, int ticks, int amplifier, double amount) {}

    private HandbookMechanics() {}

    private static Line effect(Holder<MobEffect> effect, int ticks, int amp) {
        return new Line(Kind.EFFECT, BuiltInRegistries.MOB_EFFECT.getKey(effect.value()), ticks, amp, 0);
    }

    public static Map<TasteFamily, List<List<Line>>> snapshot() {
        Map<TasteFamily, List<List<Line>>> result = new EnumMap<>(TasteFamily.class);
        for (TasteFamily family : TasteFamily.values()) {
            List<List<Line>> tiers = new ArrayList<>();
            for (int tier = 1; tier <= 3; tier++) tiers.add(lines(family, tier));
            result.put(family, List.copyOf(tiers));
        }
        return Map.copyOf(result);
    }

    private static List<Line> lines(TasteFamily family, int tier) {
        List<Line> lines = new ArrayList<>();
        switch (family) {
            case SPICY -> {
                lines.add(effect(MobEffects.MOVEMENT_SPEED, FlavorScale.durationTicks(Config.SPICY_SPEED_DURATION_SECONDS.get(), tier),
                        FlavorScale.amplifier(Config.SPICY_SPEED_AMPLIFIER.get(), tier)));
                lines.add(new Line(Kind.DAMAGE, null, 0, Config.SPICY_DAMAGE_NON_LETHAL.get() ? 1 : 0, FlavorScale.spicyDamage(tier)));
            }
            case SWEET -> lines.add(effect(MobEffects.REGENERATION, FlavorScale.durationTicks(Config.SWEET_REGENERATION_DURATION_SECONDS.get(), tier),
                    FlavorScale.amplifier(Config.SWEET_REGENERATION_AMPLIFIER.get(), tier)));
            case SALTY -> lines.add(effect(MobEffects.SATURATION, FlavorScale.durationTicks(Config.SALTY_SATURATION_DURATION_SECONDS.get(), tier),
                    Math.min(4, Config.SALTY_SATURATION_AMPLIFIER.get() + (tier == 3 ? 1 : 0))));
            case SEAFOOD -> lines.add(effect(MobEffects.WATER_BREATHING, FlavorScale.durationTicks(Config.SEAFOOD_WATER_BREATHING_DURATION_SECONDS.get(), tier), 0));
            case SOUR -> {
                lines.add(effect(MobEffects.DIG_SPEED, FlavorScale.durationTicks(Config.SOUR_HASTE_DURATION_SECONDS.get(), tier),
                        FlavorScale.amplifier(Config.SOUR_HASTE_AMPLIFIER.get(), tier)));
                if (Config.SOUR_WEAKNESS_DURATION_SECONDS.get() > 0)
                    lines.add(effect(MobEffects.WEAKNESS, FlavorScale.durationTicks(Config.SOUR_WEAKNESS_DURATION_SECONDS.get(), tier), Config.SOUR_WEAKNESS_AMPLIFIER.get()));
            }
            case BITTER -> lines.add(new Line(Kind.CLEANSE, null, 0, 0, Config.BITTER_BASE_EFFECTS_REMOVED.get() + tier - 1));
            case UMAMI -> lines.add(effect(MobEffects.ABSORPTION, FlavorScale.durationTicks(Config.UMAMI_ABSORPTION_DURATION_SECONDS.get(), tier),
                    FlavorScale.amplifier(Config.UMAMI_ABSORPTION_AMPLIFIER.get(), tier)));
            case FRESH -> {
                if (Config.FRESH_EXTINGUISH_FIRE.get()) lines.add(new Line(Kind.EXTINGUISH, null, 0, 0, 0));
                lines.add(effect(MobEffects.FIRE_RESISTANCE, FlavorScale.durationTicks(Config.FRESH_FIRE_RESISTANCE_DURATION_SECONDS.get(), tier), 0));
            }
            case GLOWING -> lines.add(effect(MobEffects.GLOWING, FlavorScale.durationTicks(Config.GLOWING_DURATION_SECONDS.get(), tier), 0));
            case METALLIC -> {
                lines.add(effect(MobEffects.MOVEMENT_SLOWDOWN, tier == 1 ? 60 : 100, 0));
                if (tier > 1) lines.add(effect(MobEffects.WEAKNESS, 60, 0));
            }
            case ROTTEN_RAW -> {
                int nausea = switch (tier) { case 1 -> Config.ROTTEN_RAW_1_NAUSEA_SECONDS.get(); case 2 -> Config.ROTTEN_RAW_2_NAUSEA_SECONDS.get(); default -> Config.ROTTEN_RAW_3_NAUSEA_SECONDS.get(); };
                int hunger = switch (tier) { case 1 -> Config.ROTTEN_RAW_1_HUNGER_SECONDS.get(); case 2 -> Config.ROTTEN_RAW_2_HUNGER_SECONDS.get(); default -> Config.ROTTEN_RAW_3_HUNGER_SECONDS.get(); };
                int amp = switch (tier) { case 1 -> Config.ROTTEN_RAW_1_HUNGER_AMPLIFIER.get(); case 2 -> Config.ROTTEN_RAW_2_HUNGER_AMPLIFIER.get(); default -> Config.ROTTEN_RAW_3_HUNGER_AMPLIFIER.get(); };
                lines.add(effect(MobEffects.CONFUSION, nausea * 20, 0));
                lines.add(effect(MobEffects.HUNGER, hunger * 20, amp));
                if (tier == 3) lines.add(effect(MobEffects.POISON, Config.ROTTEN_RAW_3_POISON_SECONDS.get() * 20, Config.ROTTEN_RAW_3_POISON_AMPLIFIER.get()));
            }
        }
        return List.copyOf(lines);
    }
}
