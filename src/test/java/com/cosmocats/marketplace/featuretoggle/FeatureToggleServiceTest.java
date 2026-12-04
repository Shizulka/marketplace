package com.cosmocats.marketplace.featuretoggle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureToggleServiceTest {

    private FeatureToggleService service;

    @BeforeEach
    void setUp() {
        service = new FeatureToggleService(new FeatureToggleProperties(Map.of(
                "cosmoCats", flag(true),
                "kittyProducts", flag(false))));
    }

    @Test
    void isEnabledShouldReturnTrueForEnabledFeature() {
        assertThat(service.isEnabled(FeatureToggleService.COSMO_CATS)).isTrue();
    }

    @Test
    void isEnabledShouldReturnFalseForDisabledFeature() {
        assertThat(service.isEnabled(FeatureToggleService.KITTY_PRODUCTS)).isFalse();
    }

    @Test
    void isEnabledShouldTreatUnknownFeatureAsDisabled() {
        assertThat(service.isEnabled("unknownFeature")).isFalse();
    }

    @Test
    void isEnabledShouldReturnFalseForNullName() {
        assertThat(service.isEnabled(null)).isFalse();
    }

    @Test
    void isEnabledShouldIgnoreCaseAndSeparatorsInName() {
        assertThat(service.isEnabled("COSMOCATS")).isTrue();
        assertThat(service.isEnabled("cosmo-cats")).isTrue();
        assertThat(service.isEnabled("COSMO_CATS")).isTrue();
        assertThat(service.isEnabled("kitty-products")).isFalse();
    }

    @Test
    void serviceShouldWorkWithoutAnyConfiguredFlags() {
        FeatureToggleService empty = new FeatureToggleService(new FeatureToggleProperties(Map.of()));

        assertThat(empty.isEnabled(FeatureToggleService.COSMO_CATS)).isFalse();
    }

    private static FeatureFlag flag(boolean enabled) {
        FeatureFlag flag = new FeatureFlag();
        flag.setEnabled(enabled);
        return flag;
    }
}
