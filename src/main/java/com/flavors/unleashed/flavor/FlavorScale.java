package com.flavors.unleashed.flavor;

import com.flavors.unleashed.Config;

public final class FlavorScale {
    private FlavorScale() {}

    public static int durationTicks(int seconds, int tier) {
        double multiplier = switch (tier) {
            case 2 -> Config.TIER_2_DURATION_MULTIPLIER.get();
            case 3 -> Config.TIER_3_DURATION_MULTIPLIER.get();
            default -> 1.0;
        };
        return (int) Math.max(1, Math.round(seconds * multiplier)) * 20;
    }

    public static int amplifier(int base, int tier) {
        int bonus = switch (tier) {
            case 2 -> Config.TIER_2_AMPLIFIER_BONUS.get();
            case 3 -> Config.TIER_3_AMPLIFIER_BONUS.get();
            default -> 0;
        };
        return Math.min(4, base + bonus);
    }

    public static double spicyDamage(int tier) {
        return Config.SPICY_DAMAGE_AMOUNT.get() * switch (tier) {
            case 2 -> Config.TIER_2_SPICY_DAMAGE_MULTIPLIER.get();
            case 3 -> Config.TIER_3_SPICY_DAMAGE_MULTIPLIER.get();
            default -> 1.0;
        };
    }
}
