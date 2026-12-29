package io.github.odieusg.swiftstring.core;

/**
 * The arithmetic behind Swiftstring, kept free of Minecraft classes so it can be unit tested.
 *
 * <p>A bow or crossbow counts "use ticks" while it is drawn. Swiftstring speeds that count up (or slows it
 * down) by a factor of {@code vanillaTicks / targetTicks}, carrying the fraction from tick to tick so the
 * total stays exact over a whole draw.
 */
public final class DrawMath {
    /** Vanilla ticks for a bow to reach full draw. */
    public static final int VANILLA_BOW_TICKS = 20;
    /** Vanilla ticks for a crossbow to charge (1.25 seconds), before Quick Charge. */
    public static final int VANILLA_CROSSBOW_TICKS = 25;

    /**
     * Crossbow charge enchantment: level L sets the base charge time to L - 1 ticks. The value is written
     * into the enchantment file as {@code add: base + 0.05 * (L - 1)} seconds; see {@link #CROSSBOW_BASE_SECONDS}.
     */
    public static final int MAX_LEVEL = 255;
    /**
     * Seconds the level-1 crossbow enchantment adds to vanilla's 1.25 seconds. 0.0025 seconds (1/20 tick)
     * above -1.25 so float rounding can't floor a whole tick away.
     */
    public static final float CROSSBOW_BASE_SECONDS = -1.2475F;
    public static final float SECONDS_PER_LEVEL = 0.05F;

    private DrawMath() {
    }

    /** Extra use ticks to add this tick (negative slows the draw down), updating the carried fraction. */
    public static int extraTicks(float[] carry, int vanillaTicks, int targetTicks) {
        if (targetTicks <= 0 || vanillaTicks <= 0 || targetTicks == vanillaTicks) {
            carry[0] = 0F;
            return 0;
        }
        carry[0] += (float) vanillaTicks / targetTicks - 1F;
        int whole = (int) Math.floor(carry[0]);
        carry[0] -= whole;
        return whole;
    }

    /** Enchantment level that makes a crossbow charge in {@code ticks} ticks. */
    public static int crossbowLevel(int ticks) {
        return clampLevel(ticks + 1);
    }

    /** Enchantment level that tells a client with Swiftstring how many ticks a bow draw takes. */
    public static int bowLevel(int ticks) {
        return clampLevel(ticks);
    }

    /** Charge ticks a crossbow gets from {@link #crossbowLevel}, the way Minecraft computes them. */
    public static int crossbowTicksForLevel(int level) {
        float seconds = 1.25F + CROSSBOW_BASE_SECONDS + SECONDS_PER_LEVEL * (level - 1);
        return (int) Math.floor(seconds * 20.0F);
    }

    private static int clampLevel(int level) {
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }
}
