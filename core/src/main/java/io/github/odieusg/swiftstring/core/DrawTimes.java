package io.github.odieusg.swiftstring.core;

/**
 * Bow full-draw ticks and crossbow base charge ticks in effect. {@link #VANILLA} means no change.
 * Also travels to clients that have the mod, as a short text value.
 */
public record DrawTimes(int bowDrawTicks, int crossbowChargeTicks) {
    public static final DrawTimes VANILLA =
            new DrawTimes(DrawMath.VANILLA_BOW_DRAW_TICKS, DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS);

    public DrawTimes {
        bowDrawTicks = Math.max(1, bowDrawTicks);
        crossbowChargeTicks = Math.max(1, crossbowChargeTicks);
    }

    public boolean isVanilla() {
        return equals(VANILLA);
    }

    /** Text form sent to clients, for example {@code "1;10;12"} (format version; bow; crossbow). */
    public String encode() {
        return "1;" + bowDrawTicks + ";" + crossbowChargeTicks;
    }

    /** Reads {@link #encode()} output; anything unreadable gives {@link #VANILLA}. */
    public static DrawTimes decode(String text) {
        if (text == null) {
            return VANILLA;
        }
        String[] parts = text.split(";");
        if (parts.length < 3 || !parts[0].equals("1")) {
            return VANILLA;
        }
        try {
            int bow = Integer.parseInt(parts[1]);
            int crossbow = Integer.parseInt(parts[2]);
            if (bow < 1 || bow > 200 || crossbow < 1 || crossbow > 200) {
                return VANILLA;
            }
            return new DrawTimes(bow, crossbow);
        } catch (NumberFormatException exception) {
            return VANILLA;
        }
    }
}
