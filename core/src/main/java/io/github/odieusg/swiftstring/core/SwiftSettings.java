package io.github.odieusg.swiftstring.core;

/** Typed, read-through view of the [swiftstring] settings. Values change live on set/reload. */
public final class SwiftSettings {
    private static final String SECTION = "swiftstring.";
    private final ConfigManager config;

    public SwiftSettings(ConfigManager config) {
        this.config = config;
    }

    public boolean enabled() { return bool("enabled"); }
    public int bowDrawTicks() { return integer("bow_draw_ticks"); }
    public int crossbowChargeTicks() { return integer("crossbow_charge_ticks"); }
    public boolean syncToClients() { return bool("sync_to_clients"); }
    public boolean crossbowPullForEveryone() { return bool("crossbow_pull_for_everyone"); }
    public boolean affectMobs() { return bool("affect_mobs"); }
    public boolean crossbowHoldToFire() { return bool("crossbow_hold_to_fire"); }

    /** The values a client needs, or {@link DrawTimes#VANILLA} when the feature is off. */
    public DrawTimes drawTimes() {
        return enabled() ? new DrawTimes(bowDrawTicks(), crossbowChargeTicks(), affectMobs()) : DrawTimes.VANILLA;
    }

    /**
     * One plain line saying whether Swiftstring is on and what it does right now, for
     * /swiftstring status (open to everyone) and the start-up log.
     *
     * @param loadError the config's load error, or null when the file loaded cleanly
     */
    public String statusLine(String loadError) {
        StringBuilder text = new StringBuilder(Swiftstring.MOD_NAME);
        if (enabled()) {
            text.append(" is ON. Bow draw ").append(ticks(bowDrawTicks()))
                    .append(" (vanilla ").append(DrawMath.VANILLA_BOW_DRAW_TICKS).append("), crossbow charge ")
                    .append(ticks(crossbowChargeTicks())).append(" (vanilla ")
                    .append(DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS).append("), hold-to-fire ")
                    .append(crossbowHoldToFire() ? "on" : "off").append(", mobs ")
                    .append(affectMobs() ? "fast too" : "at normal speed").append('.');
        } else {
            text.append(" is OFF, so bows and crossbows work as in vanilla. Saved times: bow ")
                    .append(ticks(bowDrawTicks())).append(", crossbow ").append(ticks(crossbowChargeTicks()))
                    .append(". Turn it on with /").append(Swiftstring.MOD_ID).append(" set swiftstring.enabled true.");
        }
        if (loadError != null) {
            text.append(" The config file has an error, so these are the defaults. See the server log.");
        }
        return text.toString();
    }

    private static String ticks(int ticks) {
        return ticks + (ticks == 1 ? " tick" : " ticks");
    }

    private boolean bool(String key) {
        return (Boolean) config.get(SECTION + key);
    }

    private int integer(String key) {
        long value = (Long) config.get(SECTION + key);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }
}
