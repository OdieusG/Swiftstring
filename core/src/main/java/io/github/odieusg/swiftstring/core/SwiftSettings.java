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

    private boolean bool(String key) {
        return (Boolean) config.get(SECTION + key);
    }

    private int integer(String key) {
        long value = (Long) config.get(SECTION + key);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }
}
