package io.github.odieusg.swiftstring.core;

/**
 * Bow full-draw ticks, crossbow base charge ticks and whether mobs get them too.
 * {@link #VANILLA} means no change. Also travels to clients that have the mod, as a short text value.
 */
public record DrawTimes(int bowDrawTicks, int crossbowChargeTicks, boolean affectMobs) {
    public static final DrawTimes VANILLA =
            new DrawTimes(DrawMath.VANILLA_BOW_DRAW_TICKS, DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS, false);

    public DrawTimes {
        bowDrawTicks = Math.max(1, bowDrawTicks);
        crossbowChargeTicks = Math.max(1, crossbowChargeTicks);
    }

    public DrawTimes(int bowDrawTicks, int crossbowChargeTicks) {
        this(bowDrawTicks, crossbowChargeTicks, false);
    }

    public boolean isVanilla() {
        return bowDrawTicks == DrawMath.VANILLA_BOW_DRAW_TICKS
                && crossbowChargeTicks == DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS;
    }

    /** Whether these times apply to a player ({@code true}) or a mob ({@code false}). */
    public boolean appliesTo(boolean player) {
        return player || affectMobs;
    }

    /** Text form sent to clients, for example {@code "1;10;12;0"} (format version; bow; crossbow; mobs). */
    public String encode() {
        return "1;" + bowDrawTicks + ";" + crossbowChargeTicks + ";" + (affectMobs ? 1 : 0);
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
            boolean mobs = parts.length >= 4 && parts[3].equals("1");
            if (bow < 1 || bow > 200 || crossbow < 1 || crossbow > 200) {
                return VANILLA;
            }
            return new DrawTimes(bow, crossbow, mobs);
        } catch (NumberFormatException exception) {
            return VANILLA;
        }
    }
}
