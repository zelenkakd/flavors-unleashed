package com.flavors.unleashed.client;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.tag.TasteTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class FoodTasteTooltipHandler {
    private FoodTasteTooltipHandler() {}

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !Config.SPEC.isLoaded() || !Config.SHOW_TASTE_TOOLTIPS.get()) {
            return;
        }

        int index = Math.min(1, event.getToolTip().size());
        if (Config.SPICY_ENABLED.get() && stack.is(TasteTags.SPICY)) {
            event.getToolTip().add(index++, Component.translatable("tooltip.flavors_unleashed.spicy").withStyle(ChatFormatting.RED));
        }
        if (Config.SWEET_ENABLED.get() && stack.is(TasteTags.SWEET)) {
            event.getToolTip().add(index++, Component.translatable("tooltip.flavors_unleashed.sweet").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (Config.SALTY_ENABLED.get() && stack.is(TasteTags.SALTY)) {
            event.getToolTip().add(index++, Component.translatable("tooltip.flavors_unleashed.salty").withStyle(ChatFormatting.GOLD));
        }
        if (Config.SEAFOOD_ENABLED.get() && stack.is(TasteTags.SEAFOOD)) {
            event.getToolTip().add(index++, Component.translatable("tooltip.flavors_unleashed.seafood").withStyle(ChatFormatting.AQUA));
        }
        if (Config.ROTTEN_RAW_ENABLED.get()) {
            if (stack.is(TasteTags.ROTTEN_RAW_3)) {
                event.getToolTip().add(index, Component.translatable("tooltip.flavors_unleashed.rotten_raw_3").withStyle(ChatFormatting.DARK_RED));
            } else if (stack.is(TasteTags.ROTTEN_RAW_2)) {
                event.getToolTip().add(index, Component.translatable("tooltip.flavors_unleashed.rotten_raw_2").withStyle(ChatFormatting.DARK_GREEN));
            } else if (stack.is(TasteTags.ROTTEN_RAW_1)) {
                event.getToolTip().add(index, Component.translatable("tooltip.flavors_unleashed.rotten_raw_1").withStyle(ChatFormatting.GREEN));
            }
        }
    }
}