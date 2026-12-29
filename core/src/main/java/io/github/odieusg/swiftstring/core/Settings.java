package io.github.odieusg.swiftstring.core;

/** Typed, read-through view of the [swiftstring] settings. Values change live on set/reload. */
public final class Settings {
    private static final String SECTION = "swiftstring.";
    private final ConfigManager config;

    public Settings(ConfigManager config) {
        this.config = config;
    }

    public boolean enabled() { return bool("enabled"); }
    public boolean bowEnabled() { return enabled() && bool("bow_enabled"); }
    public int bowDrawTicks() { return integer("bow_draw_ticks"); }
    public boolean crossbowEnabled() { return enabled() && bool("crossbow_enabled"); }
    public int crossbowChargeTicks() { return integer("crossbow_charge_ticks"); }
    public boolean clientAnimation() { return bool("client_animation"); }

    private boolean bool(String key) {
        return (Boolean) config.get(SECTION + key);
    }

    private int integer(String key) {
        long value = (Long) config.get(SECTION + key);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }
}
