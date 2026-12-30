package com.flavors.unleashed.client;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.flavor.FlavorData;
import com.flavors.unleashed.tag.TasteFamily;
import com.flavors.unleashed.tag.TasteRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class FoodTasteTooltipHandler {
    private FoodTasteTooltipHandler() {}

    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !Config.SPEC.isLoaded() || !Config.SHOW_TASTE_TOOLTIPS.get()) return;

        int index = Math.min(1, event.getToolTip().size());
        var matches = TasteRules.evaluate(FlavorData.clientProfile(stack), FlavorData.clientSettings());
        boolean sugarIngredient = stack.is(Items.SUGAR)
                && matches.stream().anyMatch(match -> match.family() == TasteFamily.SWEET);
        if (sugarIngredient) {
            event.getToolTip().add(index++, Component.translatable("tooltip.flavors_unleashed.ingredient_only")
                    .withStyle(ChatFormatting.GRAY));
        }
        for (TasteRules.Match match : matches) {
            event.getToolTip().add(index++, render(match));
        }
    }

    private static Component render(TasteRules.Match match) {
        String numeral = switch (match.tier()) {
            case 2 -> "II";
            case 3 -> "III";
            default -> "I";
        };
        Component label = Component.translatable("tooltip.flavors_unleashed." + match.family().id())
                .append(Component.literal(" " + numeral));
        var line = Component.empty().append(prefixForFamily(match.family()));
        if (match.status() != TasteRules.Status.ACTIVE) {
            String status = match.status() == TasteRules.Status.CANCELLED ? "cancelled" : "suppressed";
            return line.append(label.copy().withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH))
                    .append(Component.translatable("tooltip.flavors_unleashed.status." + status).withStyle(ChatFormatting.DARK_GRAY));
        }
        if (match.family() == TasteFamily.ROTTEN_RAW && match.tier() == 2) {
            return line.append(label.copy().withStyle(style -> style.withColor(TextColor.fromRgb(0x6B8E23))));
        }
        return line.append(label.copy().withStyle(colorFor(match.family(), match.tier())));
    }

    private static Component prefixForFamily(TasteFamily family) {
        char glyph = switch (family) {
            case SPICY -> '\uE000';
            case SWEET -> '\uE001';
            case SALTY -> '\uE002';
            case SEAFOOD -> '\uE003';
            case SOUR -> '\uE004';
            case BITTER -> '\uE005';
            case UMAMI -> '\uE006';
            case GLOWING -> '\uE007';
            case ROTTEN_RAW -> '\uE008';
            case FRESH -> '\uE009';
            case METALLIC -> '\uE00A';
        };
        return Component.empty()
                .append(Component.literal(String.valueOf(glyph)).withStyle(style -> style
                        .withFont(ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "taste_icons"))
                        .withColor(ChatFormatting.WHITE)))
                .append(Component.literal(" "));
    }

    private static ChatFormatting colorFor(TasteFamily family, int tier) {
        return switch (family) {
            case SPICY -> ChatFormatting.RED;
            case SWEET -> ChatFormatting.LIGHT_PURPLE;
            case SALTY -> ChatFormatting.YELLOW;
            case SEAFOOD -> ChatFormatting.DARK_AQUA;
            case SOUR -> ChatFormatting.GREEN;
            case BITTER -> ChatFormatting.GRAY;
            case UMAMI -> ChatFormatting.GOLD;
            case FRESH -> ChatFormatting.AQUA;
            case GLOWING -> ChatFormatting.WHITE;
            case METALLIC -> ChatFormatting.DARK_GRAY;
            case ROTTEN_RAW -> tier == 3 ? ChatFormatting.DARK_RED : ChatFormatting.DARK_GREEN;
        };
    }
}
