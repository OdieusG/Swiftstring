package io.github.odieusg.swiftstring.core;

import java.util.List;

public final class FeatureRegistry {
    private static final List<Feature> FEATURES = List.of(
            new Feature("swiftstring", "swiftstring")
    );

    private FeatureRegistry() {
    }

    public static List<Feature> all() {
        return FEATURES;
    }
}
