package com.flavors.unleashed.event;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.handbook.FoodDiscovery;
import com.flavors.unleashed.flavor.FlavorCombo;
import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.flavor.FlavorDefinitions;
import com.flavors.unleashed.flavor.FlavorProfile;
import com.flavors.unleashed.tag.TasteFamily;
import com.flavors.unleashed.tag.TasteRules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

public final class FoodTasteEventHandler {
    private FoodTasteEventHandler() {}

    public static void onFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !Config.SPEC.isLoaded()) return;

        FoodDiscovery.onConsume(entity, event.getItem());
        List<TasteRules.Match> matches = TasteRules.evaluateConfigured(FlavorData.serverProfile(event.getItem()));
        Map<TasteFamily, Integer> present = new EnumMap<>(TasteFamily.class);
        for (TasteRules.Match match : matches) present.put(match.family(), match.tier());
        // Combos inspect enabled tastes before same-item suppression so spoiled combinations remain possible.
        List<FlavorCombo> combos = entity instanceof Player
                ? FlavorDefinitions.matching(new FlavorProfile(present)) : List.of();

        for (TasteRules.Match match : matches) {
            if (match.status() != TasteRules.Status.ACTIVE) continue;
            int tier = match.tier();
            switch (match.family()) {
                case SPICY -> applySpicy(entity, tier, combos);
                case SWEET -> addScaled(entity, MobEffects.REGENERATION, Config.SWEET_REGENERATION_DURATION_SECONDS.get(),
                        Config.SWEET_REGENERATION_AMPLIFIER.get(), tier);
                case SALTY -> {
                    int amp = Math.min(4, Config.SALTY_SATURATION_AMPLIFIER.get() + (tier == 3 ? 1 : 0));
                    addEffect(entity, MobEffects.SATURATION, scaledDurationTicks(Config.SALTY_SATURATION_DURATION_SECONDS.get(), tier), amp);
                }
                case SEAFOOD -> addEffect(entity, MobEffects.WATER_BREATHING,
                        scaledDurationTicks(Config.SEAFOOD_WATER_BREATHING_DURATION_SECONDS.get(), tier), 0);
                case SOUR -> {
                    addScaled(entity, MobEffects.DIG_SPEED, Config.SOUR_HASTE_DURATION_SECONDS.get(),
                            Config.SOUR_HASTE_AMPLIFIER.get(), tier);
                    if (Config.SOUR_WEAKNESS_DURATION_SECONDS.get() > 0) {
                        addDebuff(entity, MobEffects.WEAKNESS, scaledDurationTicks(Config.SOUR_WEAKNESS_DURATION_SECONDS.get(), tier),
                                Config.SOUR_WEAKNESS_AMPLIFIER.get(), TasteFamily.SOUR, combos);
                    }
                }
                case BITTER -> removeHarmful(entity, Config.BITTER_BASE_EFFECTS_REMOVED.get() + tier - 1);
                case UMAMI -> addScaled(entity, MobEffects.ABSORPTION, Config.UMAMI_ABSORPTION_DURATION_SECONDS.get(),
                        Config.UMAMI_ABSORPTION_AMPLIFIER.get(), tier);
                case FRESH -> {
                    if (Config.FRESH_EXTINGUISH_FIRE.get()) entity.clearFire();
                    addEffect(entity, MobEffects.FIRE_RESISTANCE, scaledDurationTicks(Config.FRESH_FIRE_RESISTANCE_DURATION_SECONDS.get(), tier), 0);
                }
                case GLOWING -> addEffect(entity, MobEffects.GLOWING, scaledDurationTicks(Config.GLOWING_DURATION_SECONDS.get(), tier), 0);
                case METALLIC -> {
                    addDebuff(entity, MobEffects.MOVEMENT_SLOWDOWN, tier == 1 ? 60 : 100, 0, TasteFamily.METALLIC, combos);
                    if (tier > 1) addDebuff(entity, MobEffects.WEAKNESS, 60, 0, TasteFamily.METALLIC, combos);
                }
                case ROTTEN_RAW -> applyRotten(entity, tier, combos);
            }
        }
        for (FlavorCombo combo : combos) {
            for (FlavorCombo.Effect effect : combo.effects()) addEffect(entity, effect.effect(), effect.ticks(), effect.amplifier());
        }
    }

    private static void applySpicy(LivingEntity entity, int tier, List<FlavorCombo> combos) {
        addScaled(entity, MobEffects.MOVEMENT_SPEED, Config.SPICY_SPEED_DURATION_SECONDS.get(),
                Config.SPICY_SPEED_AMPLIFIER.get(), tier);
        double multiplier = switch (tier) {
            case 2 -> Config.TIER_2_SPICY_DAMAGE_MULTIPLIER.get();
            case 3 -> Config.TIER_3_SPICY_DAMAGE_MULTIPLIER.get();
            default -> 1.0;
        };
        float amount = (float) (Config.SPICY_DAMAGE_AMOUNT.get() * multiplier
                * FlavorDefinitions.debuffMultiplier(combos, TasteFamily.SPICY, null));
        if (Config.SPICY_DAMAGE_NON_LETHAL.get()) amount = Math.min(amount, entity.getHealth() - 1.0F);
        if (amount > 0.0F) entity.hurt(entity.damageSources().magic(), amount);
    }

    private static void applyRotten(LivingEntity entity, int tier, List<FlavorCombo> combos) {
        int nausea = switch (tier) {
            case 1 -> Config.ROTTEN_RAW_1_NAUSEA_SECONDS.get();
            case 2 -> Config.ROTTEN_RAW_2_NAUSEA_SECONDS.get();
            default -> Config.ROTTEN_RAW_3_NAUSEA_SECONDS.get();
        };
        int hunger = switch (tier) {
            case 1 -> Config.ROTTEN_RAW_1_HUNGER_SECONDS.get();
            case 2 -> Config.ROTTEN_RAW_2_HUNGER_SECONDS.get();
            default -> Config.ROTTEN_RAW_3_HUNGER_SECONDS.get();
        };
        int amp = switch (tier) {
            case 1 -> Config.ROTTEN_RAW_1_HUNGER_AMPLIFIER.get();
            case 2 -> Config.ROTTEN_RAW_2_HUNGER_AMPLIFIER.get();
            default -> Config.ROTTEN_RAW_3_HUNGER_AMPLIFIER.get();
        };
        addDebuff(entity, MobEffects.CONFUSION, nausea * 20, 0, TasteFamily.ROTTEN_RAW, combos);
        addDebuff(entity, MobEffects.HUNGER, hunger * 20, amp, TasteFamily.ROTTEN_RAW, combos);
        if (tier == 3) addDebuff(entity, MobEffects.POISON, Config.ROTTEN_RAW_3_POISON_SECONDS.get() * 20,
                Config.ROTTEN_RAW_3_POISON_AMPLIFIER.get(), TasteFamily.ROTTEN_RAW, combos);
    }

    private static void addDebuff(LivingEntity entity, Holder<MobEffect> effect, int ticks, int amp,
                                  TasteFamily family, List<FlavorCombo> combos) {
        double multiplier = FlavorDefinitions.debuffMultiplier(combos, family, BuiltInRegistries.MOB_EFFECT.getKey(effect.value()));
        int scaled = (int) Math.round(ticks * multiplier);
        if (scaled > 0) addEffect(entity, effect, scaled, amp);
    }

    private static void removeHarmful(LivingEntity entity, int count) {
        List<Holder<MobEffect>> harmful = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) harmful.add(instance.getEffect());
        }
        for (int i = harmful.size() - 1; i > 0; i--) {
            Collections.swap(harmful, i, entity.getRandom().nextInt(i + 1));
        }
        int removed = 0;
        for (Holder<MobEffect> effect : harmful) {
            if (removed >= count) break;
            if (entity.removeEffect(effect)) removed++;
        }
    }

    private static int scaledDurationTicks(int seconds, int tier) {
        double multiplier = switch (tier) {
            case 2 -> Config.TIER_2_DURATION_MULTIPLIER.get();
            case 3 -> Config.TIER_3_DURATION_MULTIPLIER.get();
            default -> 1.0;
        };
        return (int) Math.max(1, Math.round(seconds * multiplier)) * 20;
    }

    private static void addScaled(LivingEntity entity, Holder<MobEffect> effect, int seconds, int amp, int tier) {
        int bonus = switch (tier) {
            case 2 -> Config.TIER_2_AMPLIFIER_BONUS.get();
            case 3 -> Config.TIER_3_AMPLIFIER_BONUS.get();
            default -> 0;
        };
        addEffect(entity, effect, scaledDurationTicks(seconds, tier), Math.min(4, amp + bonus));
    }

    private static void addEffect(LivingEntity entity, Holder<MobEffect> effect, int ticks, int amp) {
        entity.addEffect(new MobEffectInstance(effect, ticks, amp));
    }
}
