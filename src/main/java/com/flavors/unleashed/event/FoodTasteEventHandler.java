package com.flavors.unleashed.event;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.tag.TasteTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

public final class FoodTasteEventHandler {
    private FoodTasteEventHandler() {}

    public static void onFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !Config.SPEC.isLoaded()) {
            return;
        }

        if (Config.SPICY_ENABLED.get() && event.getItem().is(TasteTags.SPICY)) {
            applySpicy(entity);
        }
        if (Config.SEAFOOD_ENABLED.get() && event.getItem().is(TasteTags.SEAFOOD)) {
            addEffect(entity, MobEffects.WATER_BREATHING, Config.SEAFOOD_WATER_BREATHING_DURATION_SECONDS.get(),
                    Config.SEAFOOD_WATER_BREATHING_AMPLIFIER.get());
        }
        if (Config.SALTY_ENABLED.get() && event.getItem().is(TasteTags.SALTY)) {
            addEffect(entity, MobEffects.SATURATION, Config.SALTY_SATURATION_DURATION_SECONDS.get(),
                    Config.SALTY_SATURATION_AMPLIFIER.get());
        }
        if (Config.SWEET_ENABLED.get() && event.getItem().is(TasteTags.SWEET)) {
            addEffect(entity, MobEffects.REGENERATION, Config.SWEET_REGENERATION_DURATION_SECONDS.get(),
                    Config.SWEET_REGENERATION_AMPLIFIER.get());
        }

        if (Config.ROTTEN_RAW_ENABLED.get()) {
            if (event.getItem().is(TasteTags.ROTTEN_RAW_3)) {
                addEffect(entity, MobEffects.CONFUSION, Config.ROTTEN_RAW_3_NAUSEA_SECONDS.get(), 0);
                addEffect(entity, MobEffects.HUNGER, Config.ROTTEN_RAW_3_HUNGER_SECONDS.get(), Config.ROTTEN_RAW_3_HUNGER_AMPLIFIER.get());
                addEffect(entity, MobEffects.POISON, Config.ROTTEN_RAW_3_POISON_SECONDS.get(), Config.ROTTEN_RAW_3_POISON_AMPLIFIER.get());
            } else if (event.getItem().is(TasteTags.ROTTEN_RAW_2)) {
                addEffect(entity, MobEffects.CONFUSION, Config.ROTTEN_RAW_2_NAUSEA_SECONDS.get(), 0);
                addEffect(entity, MobEffects.HUNGER, Config.ROTTEN_RAW_2_HUNGER_SECONDS.get(), Config.ROTTEN_RAW_2_HUNGER_AMPLIFIER.get());
            } else if (event.getItem().is(TasteTags.ROTTEN_RAW_1)) {
                addEffect(entity, MobEffects.CONFUSION, Config.ROTTEN_RAW_1_NAUSEA_SECONDS.get(), 0);
                addEffect(entity, MobEffects.HUNGER, Config.ROTTEN_RAW_1_HUNGER_SECONDS.get(), Config.ROTTEN_RAW_1_HUNGER_AMPLIFIER.get());
            }
        }
    }

    private static void applySpicy(LivingEntity entity) {
        addEffect(entity, MobEffects.MOVEMENT_SPEED, Config.SPICY_SPEED_DURATION_SECONDS.get(), Config.SPICY_SPEED_AMPLIFIER.get());

        float amount = Config.SPICY_DAMAGE_AMOUNT.get().floatValue();
        if (Config.SPICY_DAMAGE_NON_LETHAL.get()) {
            amount = Math.min(amount, entity.getHealth() - 1.0F);
        }
        if (amount > 0.0F) {
            entity.hurt(entity.damageSources().magic(), amount);
        }
    }

    private static void addEffect(LivingEntity entity, Holder<MobEffect> effect, int seconds, int amplifier) {
        entity.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
    }
}