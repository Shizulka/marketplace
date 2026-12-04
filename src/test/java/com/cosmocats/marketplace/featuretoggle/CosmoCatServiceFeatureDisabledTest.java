package com.cosmocats.marketplace.featuretoggle;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.application.exception.GlobalExceptionHandler;
import com.cosmocats.marketplace.application.service.CosmoCatService;
import com.cosmocats.marketplace.presentation.controller.CosmoCatController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = {FeatureToggleConfig.class, FeatureToggleService.class,
                FeatureToggleAspect.class, CosmoCatService.class},
        properties = "feature.cosmoCats.enabled=false")
class CosmoCatServiceFeatureDisabledTest {

    @Autowired
    private CosmoCatService cosmoCatService;

    @Test
    void getCosmoCatsShouldThrowWhenFeatureIsDisabled() {
        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOf(FeatureNotAvailableException.class)
                .hasMessageContaining("cosmoCats");
    }

    @Test
    void exceptionShouldExposeFeatureName() {
        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOfSatisfying(FeatureNotAvailableException.class,
                        e -> assertThat(e.getFeature()).isEqualTo("cosmoCats"));
    }

    @Test
    void endpointShouldReturnServiceUnavailableWhenFeatureIsDisabled() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new CosmoCatController(cosmoCatService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/cosmo-cats"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Feature not available"));
    }
}
