package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteFamily;

public final class FlavorIds {
    private FlavorIds() {}

    public static TasteFamily parse(String id) {
        for (TasteFamily family : TasteFamily.values()) {
            if (family.id().equals(id)) return family;
        }
        throw new IllegalArgumentException("Unknown flavor: " + id);
    }
}
