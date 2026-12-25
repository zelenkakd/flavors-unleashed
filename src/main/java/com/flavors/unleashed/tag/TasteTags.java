package com.flavors.unleashed.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class TasteTags {
    public static final TagKey<Item> SPICY = create("spicy");
    public static final TagKey<Item> SWEET = create("sweet");
    public static final TagKey<Item> SALTY = create("salty");
    public static final TagKey<Item> SEAFOOD = create("seafood");
    public static final TagKey<Item> ROTTEN_RAW_1 = create("rotten_raw_1");
    public static final TagKey<Item> ROTTEN_RAW_2 = create("rotten_raw_2");
    public static final TagKey<Item> ROTTEN_RAW_3 = create("rotten_raw_3");

    private TasteTags() {}

    private static TagKey<Item> create(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("foodtastes", path));
    }
}