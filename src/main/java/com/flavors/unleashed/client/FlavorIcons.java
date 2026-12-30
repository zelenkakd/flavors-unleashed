package com.flavors.unleashed.client;

import com.flavors.unleashed.tag.TasteFamily;
import net.minecraft.resources.ResourceLocation;

public final class FlavorIcons {
    private FlavorIcons() {}

    public static String textureName(TasteFamily family) {
        return switch (family) {
            case SPICY -> "spicy";
            case SWEET -> "sweet";
            case SALTY -> "salty";
            case SEAFOOD -> "seafood";
            case SOUR -> "sour";
            case BITTER -> "bitter";
            case UMAMI -> "umami";
            case FRESH -> "fresh";
            case GLOWING -> "shiny";
            case METALLIC -> "metallic";
            case ROTTEN_RAW -> "rottenunfresh";
        };
    }

    public static int size(TasteFamily family) {
        return 8;
    }

    public static ResourceLocation texture(TasteFamily family) {
        return ResourceLocation.fromNamespaceAndPath("flavors_unleashed", "textures/font/" + textureName(family) + ".png");
    }
}
