package com.flavors.unleashed.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class TasteTags {
    public static final TagKey<Item> SPICY = create("spicy");
    public static final TagKey<Item> SPICY_2 = create("spicy_2");
    public static final TagKey<Item> SPICY_3 = create("spicy_3");
    public static final TagKey<Item> SWEET = create("sweet");
    public static final TagKey<Item> SWEET_2 = create("sweet_2");
    public static final TagKey<Item> SWEET_3 = create("sweet_3");
    public static final TagKey<Item> SALTY = create("salty");
    public static final TagKey<Item> SALTY_2 = create("salty_2");
    public static final TagKey<Item> SALTY_3 = create("salty_3");
    public static final TagKey<Item> SEAFOOD = create("seafood");
    public static final TagKey<Item> SEAFOOD_2 = create("seafood_2");
    public static final TagKey<Item> SEAFOOD_3 = create("seafood_3");
    public static final TagKey<Item> SOUR = create("sour");
    public static final TagKey<Item> SOUR_2 = create("sour_2");
    public static final TagKey<Item> SOUR_3 = create("sour_3");
    public static final TagKey<Item> BITTER = create("bitter");
    public static final TagKey<Item> BITTER_2 = create("bitter_2");
    public static final TagKey<Item> BITTER_3 = create("bitter_3");
    public static final TagKey<Item> UMAMI = create("umami");
    public static final TagKey<Item> UMAMI_2 = create("umami_2");
    public static final TagKey<Item> UMAMI_3 = create("umami_3");
    public static final TagKey<Item> FRESH = create("fresh");
    public static final TagKey<Item> FRESH_2 = create("fresh_2");
    public static final TagKey<Item> FRESH_3 = create("fresh_3");
    public static final TagKey<Item> GLOWING = create("glowing");
    public static final TagKey<Item> GLOWING_2 = create("glowing_2");
    public static final TagKey<Item> GLOWING_3 = create("glowing_3");
    public static final TagKey<Item> METALLIC = create("metallic");
    public static final TagKey<Item> METALLIC_2 = create("metallic_2");
    public static final TagKey<Item> METALLIC_3 = create("metallic_3");
    public static final TagKey<Item> ROTTEN_RAW_1 = create("rotten_raw_1");
    public static final TagKey<Item> ROTTEN_RAW_2 = create("rotten_raw_2");
    public static final TagKey<Item> ROTTEN_RAW_3 = create("rotten_raw_3");

    private TasteTags() {}

    private static TagKey<Item> create(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("foodtastes", path));
    }
}
