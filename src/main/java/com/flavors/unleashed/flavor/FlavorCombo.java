package com.flavors.unleashed.flavor;

import com.flavors.unleashed.tag.TasteFamily;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

public record FlavorCombo(ResourceLocation id, Map<TasteFamily, Integer> requires,
                          List<Map<TasteFamily, Integer>> anyOf, int minDistinct, Set<TasteFamily> forbidden,
                          List<Effect> effects, List<Reduction> cancels) {
    public record Effect(Holder<MobEffect> effect, int ticks, int amplifier) {}
    public record Reduction(TasteFamily flavor, ResourceLocation effect, double multiplier) {}

    public boolean matches(FlavorProfile profile) {
        if (!satisfies(profile, requires) || profile.levels().size() < minDistinct) return false;
        if (forbidden.stream().anyMatch(f -> profile.level(f) > 0)) return false;
        return anyOf.isEmpty() || anyOf.stream().anyMatch(group -> satisfies(profile, group));
    }

    private static boolean satisfies(FlavorProfile profile, Map<TasteFamily, Integer> requirements) {
        return requirements.entrySet().stream().allMatch(e -> profile.level(e.getKey()) >= e.getValue());
    }

    private static Map<TasteFamily, Integer> readRequirements(JsonObject json) {
        Map<TasteFamily, Integer> result = new EnumMap<>(TasteFamily.class);
        json.entrySet().forEach(e -> {
            int level = e.getValue().getAsInt();
            if (level < 1 || level > 3) throw new IllegalArgumentException("Invalid flavor level " + level);
            result.put(FlavorIds.parse(e.getKey()), level);
        });
        return Map.copyOf(result);
    }

    public static FlavorCombo parse(JsonObject json) {
        ResourceLocation id = ResourceLocation.parse(json.get("id").getAsString());
        Map<TasteFamily, Integer> requires = json.has("requires") ? readRequirements(json.getAsJsonObject("requires")) : Map.of();
        List<Map<TasteFamily, Integer>> any = new ArrayList<>();
        if (json.has("any_of")) for (JsonElement e : json.getAsJsonArray("any_of")) any.add(readRequirements(e.getAsJsonObject()));
        Set<TasteFamily> forbidden = EnumSet.noneOf(TasteFamily.class);
        if (json.has("forbidden")) for (JsonElement e : json.getAsJsonArray("forbidden")) forbidden.add(FlavorIds.parse(e.getAsString()));
        List<Effect> effects = new ArrayList<>();
        if (json.has("effects")) for (JsonElement e : json.getAsJsonArray("effects")) {
            JsonObject obj = e.getAsJsonObject();
            ResourceLocation effectId = ResourceLocation.parse(obj.get("effect").getAsString());
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getHolder(effectId)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown effect " + effectId));
            int ticks = obj.get("duration_ticks").getAsInt();
            int amp = obj.get("amplifier").getAsInt();
            if (ticks < 1 || ticks > 72000 || amp < 0 || amp > 4) throw new IllegalArgumentException("Invalid effect duration or amplifier");
            effects.add(new Effect(effect, ticks, amp));
        }
        List<Reduction> cancels = new ArrayList<>();
        if (json.has("cancels")) for (JsonElement e : json.getAsJsonArray("cancels")) {
            JsonObject obj = e.getAsJsonObject();
            TasteFamily flavor = obj.has("flavor") ? FlavorIds.parse(obj.get("flavor").getAsString()) : null;
            ResourceLocation effect = obj.has("effect") ? ResourceLocation.parse(obj.get("effect").getAsString()) : null;
            if ((flavor == null) == (effect == null)) throw new IllegalArgumentException("Specify one flavor or effect");
            double multiplier = obj.has("duration_multiplier") ? obj.get("duration_multiplier").getAsDouble() : 0;
            if (!Double.isFinite(multiplier) || multiplier < 0 || multiplier > 1) throw new IllegalArgumentException("Invalid reduction");
            cancels.add(new Reduction(flavor, effect, multiplier));
        }
        int min = json.has("min_distinct") ? json.get("min_distinct").getAsInt() : 0;
        if (min < 0 || min > TasteFamily.values().length) throw new IllegalArgumentException("Invalid distinct count");
        return new FlavorCombo(id, requires, List.copyOf(any), min, Set.copyOf(forbidden), List.copyOf(effects), List.copyOf(cancels));
    }
}
