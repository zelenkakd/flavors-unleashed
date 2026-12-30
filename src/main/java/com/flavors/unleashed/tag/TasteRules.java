package com.flavors.unleashed.tag;

import com.flavors.unleashed.Config;
import com.flavors.unleashed.flavor.FlavorProfile;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.ItemStack;

public final class TasteRules {
    public enum Status { ACTIVE, CANCELLED, SUPPRESSED }

    public record Match(TasteFamily family, int tier, Status status) {}

    public record Settings(Set<TasteFamily> enabled, boolean conflicts, boolean rottenSuppresses, boolean spicyFreshCancel) {
        public Settings {
            enabled = Set.copyOf(enabled);
        }

        public int flags() {
            int flags = 0;
            for (TasteFamily family : enabled) flags |= 1 << family.ordinal();
            if (conflicts) flags |= 1 << 16;
            if (rottenSuppresses) flags |= 1 << 17;
            if (spicyFreshCancel) flags |= 1 << 18;
            return flags;
        }

        public static Settings fromFlags(int flags) {
            Set<TasteFamily> enabled = EnumSet.noneOf(TasteFamily.class);
            for (TasteFamily family : TasteFamily.values()) if ((flags & (1 << family.ordinal())) != 0) enabled.add(family);
            return new Settings(enabled, (flags & (1 << 16)) != 0, (flags & (1 << 17)) != 0, (flags & (1 << 18)) != 0);
        }
    }

    private TasteRules() {}

    public static List<Match> evaluate(ItemStack stack, Set<TasteFamily> enabled, boolean conflicts,
                                       boolean rottenSuppresses, boolean spicyFreshCancel) {
        return evaluate(FlavorProfile.fromTags(stack), enabled, conflicts, rottenSuppresses, spicyFreshCancel);
    }

    public static List<Match> evaluate(FlavorProfile profile, Set<TasteFamily> enabled, boolean conflicts,
                                       boolean rottenSuppresses, boolean spicyFreshCancel) {
        List<Match> matches = new ArrayList<>();
        for (TasteFamily family : TasteFamily.values()) {
            if (!enabled.contains(family)) continue;
            int tier = profile.level(family);
            if (tier > 0) matches.add(new Match(family, tier, Status.ACTIVE));
        }

        boolean rotten = matches.stream().anyMatch(m -> m.family() == TasteFamily.ROTTEN_RAW);
        boolean spicy = matches.stream().anyMatch(m -> m.family() == TasteFamily.SPICY);
        boolean fresh = matches.stream().anyMatch(m -> m.family() == TasteFamily.FRESH);
        if (conflicts && rottenSuppresses && rotten) {
            matches.replaceAll(m -> m.family() == TasteFamily.ROTTEN_RAW ? m : new Match(m.family(), m.tier(), Status.SUPPRESSED));
        } else if (conflicts && spicyFreshCancel && spicy && fresh) {
            matches.replaceAll(m -> m.family() == TasteFamily.SPICY || m.family() == TasteFamily.FRESH
                    ? new Match(m.family(), m.tier(), Status.CANCELLED) : m);
        }
        return List.copyOf(matches);
    }

    // Both consumers use the same enabled-family and conflict settings.
    public static List<Match> evaluateConfigured(ItemStack stack) {
        return evaluateConfigured(FlavorProfile.fromTags(stack));
    }

    public static List<Match> evaluateConfigured(FlavorProfile profile) {
        return evaluate(profile, configuredSettings());
    }

    public static List<Match> evaluate(FlavorProfile profile, Settings settings) {
        return evaluate(profile, settings.enabled(), settings.conflicts(), settings.rottenSuppresses(), settings.spicyFreshCancel());
    }

    public static Settings configuredSettings() {
        if (!Config.SPEC.isLoaded()) return new Settings(Set.of(), false, false, false);
        Set<TasteFamily> enabled = EnumSet.noneOf(TasteFamily.class);
        if (Config.SPICY_ENABLED.get()) enabled.add(TasteFamily.SPICY);
        if (Config.SWEET_ENABLED.get()) enabled.add(TasteFamily.SWEET);
        if (Config.SALTY_ENABLED.get()) enabled.add(TasteFamily.SALTY);
        if (Config.SEAFOOD_ENABLED.get()) enabled.add(TasteFamily.SEAFOOD);
        if (Config.SOUR_ENABLED.get()) enabled.add(TasteFamily.SOUR);
        if (Config.BITTER_ENABLED.get()) enabled.add(TasteFamily.BITTER);
        if (Config.UMAMI_ENABLED.get()) enabled.add(TasteFamily.UMAMI);
        if (Config.FRESH_ENABLED.get()) enabled.add(TasteFamily.FRESH);
        if (Config.GLOWING_ENABLED.get()) enabled.add(TasteFamily.GLOWING);
        if (Config.METALLIC_ENABLED.get()) enabled.add(TasteFamily.METALLIC);
        if (Config.ROTTEN_RAW_ENABLED.get()) enabled.add(TasteFamily.ROTTEN_RAW);
        return new Settings(enabled, Config.CONFLICTS_ENABLED.get(),
                Config.ROTTEN_SUPPRESSES_OTHER_TASTES.get(), Config.SPICY_FRESH_MUTUAL_CANCEL.get());
    }
}
