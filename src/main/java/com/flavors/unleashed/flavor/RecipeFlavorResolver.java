package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteFamily;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.slf4j.Logger;

public final class RecipeFlavorResolver {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TagKey<Item> VEGETABLE = common("foods/vegetable");
    private static final TagKey<Item> RAW_FISH = common("foods/raw_fish");
    private static final TagKey<Item> COOKED_FISH = common("foods/cooked_fish");
    private static final Set<String> VANILLA_TYPES = Set.of("crafting", "smelting", "smoking", "campfire_cooking");

    private RecipeFlavorResolver() {}

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public static Map<ResourceLocation, FlavorProfile> resolve(MinecraftServer server) {
        Map<ResourceLocation, FlavorProfile> base = new HashMap<>();
        Map<ResourceLocation, FlavorProfile> overrides = FlavorDefinitions.overrides();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = item.getDefaultInstance();
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (FlavorData.isPotion(stack)) continue;
            FlavorProfile profile = overrides.get(id);
            if (profile == null) profile = stack.is(VEGETABLE) ? FlavorProfile.EMPTY : FlavorProfile.fromTags(stack);
            if (overrides.get(id) == null && stack.is(RAW_FISH) && !stack.is(VEGETABLE)) {
                Map<TasteFamily, Integer> fish = new EnumMap<>(TasteFamily.class);
                fish.putAll(profile.levels());
                fish.put(TasteFamily.SEAFOOD, 1);
                fish.put(TasteFamily.ROTTEN_RAW, 1);
                profile = new FlavorProfile(fish);
            }
            if (stack.is(COOKED_FISH)) profile = withoutRotten(profile);
            if (!profile.levels().isEmpty()) base.put(id, profile);
        }

        Map<ResourceLocation, FlavorProfile> current = new HashMap<>(base);
        for (int pass = 0; pass < 4; pass++) {
            Map<ResourceLocation, FlavorProfile> next = new HashMap<>(base);
            for (var holder : server.getRecipeManager().getRecipes()) {
                Recipe<?> recipe = holder.value();
                ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
                if (type == null || type.getPath().contains("brew") || type.getPath().contains("potion")) continue;
                if (type.getNamespace().equals("minecraft") && !VANILLA_TYPES.contains(type.getPath())) continue;
                try {
                    ItemStack result = recipe.getResultItem(server.registryAccess());
                    if (result.isEmpty() || !result.has(DataComponents.FOOD) || FlavorData.isPotion(result)) continue;
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(result.getItem());
                    if (overrides.containsKey(id) || result.is(VEGETABLE)) continue;
                    FlavorProfile derived = combine(recipe.getIngredients(), current);
                    if (isHeat(type) || result.is(COOKED_FISH)) derived = withoutRotten(derived);
                    FlavorProfile merged = strongest(next.getOrDefault(id, FlavorProfile.EMPTY), derived);
                    if (!merged.levels().isEmpty()) next.put(id, merged);
                } catch (RuntimeException e) {
                    LOGGER.debug("Skipping recipe {} for flavor inheritance", holder.id(), e);
                }
            }
            if (next.equals(current)) break;
            current = next;
        }
        return Map.copyOf(current);
    }

    private static boolean isHeat(ResourceLocation type) {
        return Set.of("smelting", "smoking", "campfire_cooking", "cooking").contains(type.getPath());
    }

    private static FlavorProfile combine(List<Ingredient> ingredients, Map<ResourceLocation, FlavorProfile> profiles) {
        Map<TasteFamily, Integer> totals = new EnumMap<>(TasteFamily.class);
        for (Ingredient ingredient : ingredients) {
            if (ingredient.isEmpty()) continue;
            Set<ResourceLocation> candidates = new HashSet<>();
            Map<TasteFamily, Integer> counts = new EnumMap<>(TasteFamily.class);
            Map<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
            for (ItemStack stack : ingredient.getItems()) {
                if (stack.isEmpty()) continue;
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (!candidates.add(id) || FlavorData.isPotion(stack)) continue;
                FlavorProfile profile = profiles.getOrDefault(id, FlavorProfile.EMPTY);
                profile.levels().forEach((family, level) -> {
                    counts.merge(family, 1, Integer::sum);
                    levels.merge(family, level, Integer::sum);
                });
            }
            if (candidates.isEmpty()) continue;
            counts.forEach((family, count) -> {
                if (count * 2 > candidates.size()) {
                    totals.merge(family, Math.max(1, levels.get(family) / count), (a, b) -> Math.min(3, a + b));
                }
            });
        }
        return topFour(totals);
    }

    private static FlavorProfile strongest(FlavorProfile a, FlavorProfile b) {
        Map<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
        levels.putAll(a.levels());
        b.levels().forEach((family, level) -> levels.merge(family, level, Math::max));
        return topFour(levels);
    }

    private static FlavorProfile topFour(Map<TasteFamily, Integer> levels) {
        List<Map.Entry<TasteFamily, Integer>> entries = new ArrayList<>(levels.entrySet());
        entries.sort(Map.Entry.<TasteFamily, Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(e -> e.getKey().id()));
        Map<TasteFamily, Integer> result = new EnumMap<>(TasteFamily.class);
        entries.stream().limit(4).forEach(e -> result.put(e.getKey(), e.getValue()));
        return new FlavorProfile(result);
    }

    private static FlavorProfile withoutRotten(FlavorProfile profile) {
        Map<TasteFamily, Integer> levels = new EnumMap<>(TasteFamily.class);
        levels.putAll(profile.levels());
        levels.remove(TasteFamily.ROTTEN_RAW);
        return new FlavorProfile(levels);
    }
}
