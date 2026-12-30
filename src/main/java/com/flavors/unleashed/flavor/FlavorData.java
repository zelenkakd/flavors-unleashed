package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteRules;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;

public final class FlavorData {
    private static volatile Map<ResourceLocation, FlavorProfile> server = Map.of();
    private static volatile Map<ResourceLocation, FlavorProfile> client;
    private static volatile TasteRules.Settings clientSettings;
    private static final Map<ResourceLocation, FlavorProfile> pending = new java.util.HashMap<>();
    private FlavorData() {}

    public static boolean isPotion(ItemStack stack) {
        return stack.has(DataComponents.POTION_CONTENTS) || stack.is(Items.POTION)
                || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.TIPPED_ARROW);
    }

    public static FlavorProfile serverProfile(ItemStack stack) {
        if (stack.isEmpty() || isPotion(stack)) return FlavorProfile.EMPTY;
        return server.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()), FlavorProfile.EMPTY);
    }

    public static FlavorProfile clientProfile(ItemStack stack) {
        if (stack.isEmpty() || isPotion(stack)) return FlavorProfile.EMPTY;
        Map<ResourceLocation, FlavorProfile> synced = client;
        return synced == null ? FlavorProfile.fromTags(stack)
                : synced.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()), FlavorProfile.EMPTY);
    }

    public static Map<ResourceLocation, FlavorProfile> clientSnapshot() {
        Map<ResourceLocation, FlavorProfile> synced = client;
        return synced == null ? Map.of() : synced;
    }

    public static void setServer(Map<ResourceLocation, FlavorProfile> profiles) {
        server = Map.copyOf(profiles);
    }

    public static Map<ResourceLocation, FlavorProfile> serverSnapshot() {
        return server;
    }

    public static void setClient(Map<ResourceLocation, FlavorProfile> profiles) {
        client = Map.copyOf(profiles);
    }

    public static TasteRules.Settings clientSettings() {
        TasteRules.Settings settings = clientSettings;
        return settings == null ? TasteRules.configuredSettings() : settings;
    }

    public static synchronized void acceptChunk(boolean first, boolean last, Map<ResourceLocation, FlavorProfile> profiles,
                                                 TasteRules.Settings settings) {
        if (first) pending.clear();
        pending.putAll(profiles);
        if (last) {
            clientSettings = settings;
            client = Map.copyOf(pending);
            pending.clear();
        }
    }

    public static synchronized void clearClient() {
        client = null;
        clientSettings = null;
        pending.clear();
    }
}
