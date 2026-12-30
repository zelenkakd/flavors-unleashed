package com.flavors.unleashed.handbook;

import com.flavors.unleashed.flavor.FlavorCombo;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public final class HandbookClientData {
    private static volatile Set<ResourceLocation> discovered = Set.of();
    private static volatile List<FlavorCombo> combos = List.of();
    private static volatile Map<com.flavors.unleashed.tag.TasteFamily, List<List<HandbookMechanics.Line>>> mechanics = Map.of();

    private HandbookClientData() {}

    public static synchronized void discover(boolean reset, Set<ResourceLocation> ids) {
        Set<ResourceLocation> next = reset ? new HashSet<>() : new HashSet<>(discovered);
        next.addAll(ids);
        discovered = Set.copyOf(next);
    }

    public static Set<ResourceLocation> discovered() { return discovered; }
    public static List<FlavorCombo> combos() { return combos; }
    public static Map<com.flavors.unleashed.tag.TasteFamily, List<List<HandbookMechanics.Line>>> mechanics() { return mechanics; }

    public static void setDefinitions(List<FlavorCombo> next, Map<com.flavors.unleashed.tag.TasteFamily, List<List<HandbookMechanics.Line>>> values) {
        combos = List.copyOf(next);
        mechanics = Map.copyOf(values);
    }

    public static synchronized void clear() {
        discovered = Set.of();
        combos = List.of();
        mechanics = Map.of();
    }
}
