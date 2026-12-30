package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteFamily;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

public record FlavorProfile(Map<TasteFamily, Integer> levels) {
    public static final FlavorProfile EMPTY = new FlavorProfile(Map.of());

    public FlavorProfile {
        EnumMap<TasteFamily, Integer> copy = new EnumMap<>(TasteFamily.class);
        levels.forEach((family, level) -> {
            if (level > 0) copy.put(family, Math.min(3, level));
        });
        levels = Map.copyOf(copy);
    }

    public int level(TasteFamily family) {
        return levels.getOrDefault(family, 0);
    }

    public static FlavorProfile fromTags(ItemStack stack) {
        EnumMap<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
        for (TasteFamily family : TasteFamily.values()) {
            int tier = family.getTier(stack);
            if (tier > 0) levels.put(family, tier);
        }
        return new FlavorProfile(levels);
    }
}
