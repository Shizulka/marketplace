package com.cosmocats.marketplace.featuretoggle;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {FeatureToggleConfig.class, FeatureToggleService.class})
class FeatureTogglePropertiesFileTest {

    @Autowired
    private FeatureToggleService featureToggleService;

    @Autowired
    private FeatureToggleProperties properties;

    @Test
    void defaultFlagsShouldBeLoadedFromApplicationYaml() {
        assertThat(featureToggleService.isEnabled(FeatureToggleService.COSMO_CATS)).isTrue();
        assertThat(featureToggleService.isEnabled(FeatureToggleService.KITTY_PRODUCTS)).isFalse();
    }

    @Test
    void propertiesShouldHoldBothFlagsFromConfiguration() {
        assertThat(properties.getFlags()).hasSize(2);
    }
}
