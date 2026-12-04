package com.cosmocats.marketplace.featuretoggle;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class FeatureToggleService {

    public static final String COSMO_CATS = "cosmoCats";
    public static final String KITTY_PRODUCTS = "kittyProducts";

    private final Map<String, Boolean> enabledByName;

    public FeatureToggleService(FeatureToggleProperties properties) {
        Map<String, Boolean> map = new HashMap<>();
        properties.getFlags().forEach((name, flag) -> map.put(normalize(name), flag.isEnabled()));
        this.enabledByName = Map.copyOf(map);
    }

    public boolean isEnabled(String feature) {
        if (feature == null) {
            return false;
        }
        return enabledByName.getOrDefault(normalize(feature), false);
    }

    private static String normalize(String name) {
        return name.replace("-", "").replace("_", "").toLowerCase(Locale.ROOT);
    }
}
