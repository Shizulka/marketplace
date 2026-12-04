package com.cosmocats.marketplace.featuretoggle;

import java.util.Map;

public class FeatureToggleProperties {

    private final Map<String, FeatureFlag> flags;

    public FeatureToggleProperties(Map<String, FeatureFlag> flags) {
        this.flags = Map.copyOf(flags);
    }

    public Map<String, FeatureFlag> getFlags() {
        return flags;
    }
}
