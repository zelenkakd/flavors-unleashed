package com.flavors.unleashed.tag;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum TasteFamily {
    SPICY("spicy", TasteTags.SPICY, TasteTags.SPICY_2, TasteTags.SPICY_3),
    SWEET("sweet", TasteTags.SWEET, TasteTags.SWEET_2, TasteTags.SWEET_3),
    SALTY("salty", TasteTags.SALTY, TasteTags.SALTY_2, TasteTags.SALTY_3),
    SEAFOOD("seafood", TasteTags.SEAFOOD, TasteTags.SEAFOOD_2, TasteTags.SEAFOOD_3),
    SOUR("sour", TasteTags.SOUR, TasteTags.SOUR_2, TasteTags.SOUR_3),
    BITTER("bitter", TasteTags.BITTER, TasteTags.BITTER_2, TasteTags.BITTER_3),
    UMAMI("umami", TasteTags.UMAMI, TasteTags.UMAMI_2, TasteTags.UMAMI_3),
    FRESH("fresh", TasteTags.FRESH, TasteTags.FRESH_2, TasteTags.FRESH_3),
    GLOWING("glowing", TasteTags.GLOWING, TasteTags.GLOWING_2, TasteTags.GLOWING_3),
    METALLIC("metallic", TasteTags.METALLIC, TasteTags.METALLIC_2, TasteTags.METALLIC_3),
    ROTTEN_RAW("rotten_raw", TasteTags.ROTTEN_RAW_1, TasteTags.ROTTEN_RAW_2, TasteTags.ROTTEN_RAW_3);

    private final String id;
    private final TagKey<Item> tier1;
    private final TagKey<Item> tier2;
    private final TagKey<Item> tier3;

    TasteFamily(String id, TagKey<Item> tier1, TagKey<Item> tier2, TagKey<Item> tier3) {
        this.id = id;
        this.tier1 = tier1;
        this.tier2 = tier2;
        this.tier3 = tier3;
    }

    public String id() {
        return id;
    }

    public int getTier(ItemStack stack) {
        if (stack.is(tier3)) return 3;
        if (stack.is(tier2)) return 2;
        if (stack.is(tier1)) return 1;
        return 0;
    }
}
