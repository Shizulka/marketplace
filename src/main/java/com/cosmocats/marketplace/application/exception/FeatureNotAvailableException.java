package com.cosmocats.marketplace.application.exception;

public class FeatureNotAvailableException extends RuntimeException {

    private final String feature;

    public FeatureNotAvailableException(String feature) {
        super("Feature '" + feature + "' is not available.");
        this.feature = feature;
    }

    public String getFeature() {
        return feature;
    }
}
