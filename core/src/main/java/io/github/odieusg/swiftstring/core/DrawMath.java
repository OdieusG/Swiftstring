package io.github.odieusg.swiftstring.core;

/** The arithmetic behind faster draws, kept free of Minecraft classes so it can be unit tested. */
public final class DrawMath {
    public static final int VANILLA_BOW_DRAW_TICKS = 20;
    public static final int VANILLA_CROSSBOW_CHARGE_TICKS = 25;
    public static final int DEFAULT_BOW_DRAW_TICKS = 10;
    public static final int DEFAULT_CROSSBOW_CHARGE_TICKS = 12;

    private DrawMath() {
    }

    /**
     * How many vanilla ticks of bow draw {@code heldTicks} real ticks count as, so a bow held for
     * {@code drawTicks} counts as the vanilla 20. Rounded down, like vanilla's whole ticks.
     */
    public static int scaledBowTicks(int heldTicks, int drawTicks) {
        if (heldTicks <= 0 || drawTicks == VANILLA_BOW_DRAW_TICKS) {
            return heldTicks;
        }
        long scaled = (long) heldTicks * VANILLA_BOW_DRAW_TICKS / Math.max(1, drawTicks);
        return (int) Math.min(Integer.MAX_VALUE / 2, scaled);
    }

    /**
     * Crossbow charge ticks after Swiftstring: vanilla's result (which already includes Quick
     * Charge) times the configured share of vanilla's 25. Never below 1 tick.
     */
    public static int scaledCrossbowCharge(int vanillaChargeTicks, int chargeTicks) {
        if (chargeTicks == VANILLA_CROSSBOW_CHARGE_TICKS) {
            return vanillaChargeTicks;
        }
        if (vanillaChargeTicks <= 0) {
            return vanillaChargeTicks;
        }
        int scaled = Math.round((float) vanillaChargeTicks * chargeTicks / VANILLA_CROSSBOW_CHARGE_TICKS);
        return Math.max(1, scaled);
    }

    /** Lowest and highest level an enchantment can have on an item. */
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 255;
    /** Level of swiftstring:crossbow_charge that changes the charge time by 0 ticks (its data pack file matches). */
    public static final int CROSSBOW_LEVEL_FOR_NO_CHANGE = 51;

    /**
     * Level of the hidden swiftstring:crossbow_charge enchantment that turns a crossbow charging in
     * {@code vanillaTicks} into one charging in {@code targetTicks}. Each level is one tick; the data
     * pack adds half a tick so rounding never lands on the wrong side. 0 means it can't be done.
     */
    public static int crossbowLevel(int vanillaTicks, int targetTicks) {
        int level = targetTicks - vanillaTicks + CROSSBOW_LEVEL_FOR_NO_CHANGE;
        return level < MIN_LEVEL || level > MAX_LEVEL ? 0 : level;
    }

    /** Vanilla bow power for whole ticks held, copied from BowItem.getPowerForTime. */
    public static float bowPower(int heldTicks) {
        float pow = heldTicks / 20.0F;
        pow = (pow * pow + pow * 2.0F) / 3.0F;
        return Math.min(pow, 1.0F);
    }
}
