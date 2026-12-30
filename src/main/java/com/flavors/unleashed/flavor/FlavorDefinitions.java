package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteFamily;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class FlavorDefinitions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static volatile Map<ResourceLocation, FlavorProfile> overrides = Map.of();
    private static volatile List<FlavorCombo> combos = List.of();

    private FlavorDefinitions() {}

    public static Map<ResourceLocation, FlavorProfile> overrides() { return overrides; }
    public static List<FlavorCombo> combos() { return combos; }

    public static void loadOverrides(Map<ResourceLocation, JsonElement> files) {
        Map<ResourceLocation, FlavorProfile> result = new HashMap<>();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file -> {
            try {
                Map<ResourceLocation, FlavorProfile> parsed = new HashMap<>();
                file.getValue().getAsJsonObject().getAsJsonObject("items").entrySet().forEach(item -> {
                    Map<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
                    item.getValue().getAsJsonObject().entrySet().forEach(e -> {
                        int level = e.getValue().getAsInt();
                        if (level < 1 || level > 3) throw new IllegalArgumentException("Invalid level");
                        levels.put(FlavorIds.parse(e.getKey()), level);
                    });
                    parsed.put(ResourceLocation.parse(item.getKey()), new FlavorProfile(levels));
                });
                result.putAll(parsed);
            } catch (RuntimeException e) {
                LOGGER.warn("Invalid flavor override {}: {}", file.getKey(), e.getMessage());
            }
        });
        overrides = Map.copyOf(result);
    }

    public static void loadCombos(Map<ResourceLocation, JsonElement> files) {
        Map<ResourceLocation, FlavorCombo> result = new HashMap<>();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file -> {
            try {
                FlavorCombo combo = FlavorCombo.parse(file.getValue().getAsJsonObject());
                result.put(combo.id(), combo);
            } catch (RuntimeException e) {
                LOGGER.warn("Invalid flavor combo {}: {}", file.getKey(), e.getMessage());
            }
        });
        combos = result.values().stream().sorted(java.util.Comparator.comparing(c -> c.id().toString())).toList();
    }

    public static List<FlavorCombo> matching(FlavorProfile profile) {
        return combos.stream().filter(c -> c.matches(profile)).toList();
    }

    public static double debuffMultiplier(List<FlavorCombo> matches, TasteFamily family, ResourceLocation effect) {
        double multiplier = 1;
        for (FlavorCombo combo : matches) for (FlavorCombo.Reduction reduction : combo.cancels()) {
            if (reduction.flavor() == family || (effect != null && effect.equals(reduction.effect()))) {
                multiplier *= reduction.multiplier();
            }
        }
        return multiplier;
    }
}
