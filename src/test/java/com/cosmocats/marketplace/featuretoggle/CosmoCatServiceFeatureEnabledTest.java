package com.cosmocats.marketplace.featuretoggle;

import com.cosmocats.marketplace.application.service.CosmoCatService;
import com.cosmocats.marketplace.presentation.controller.CosmoCatController;
import com.cosmocats.marketplace.application.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = {FeatureToggleConfig.class, FeatureToggleService.class,
                FeatureToggleAspect.class, CosmoCatService.class},
        properties = "feature.cosmoCats.enabled=true")
class CosmoCatServiceFeatureEnabledTest {

    @Autowired
    private CosmoCatService cosmoCatService;

    @Test
    void getCosmoCatsShouldReturnCatsWhenFeatureIsEnabled() {
        assertThat(AopUtils.isAopProxy(cosmoCatService)).isTrue();
        assertThat(cosmoCatService.getCosmoCats()).containsExactly("Murzik", "Luna", "Comet");
    }

    @Test
    void endpointShouldReturnOkWhenFeatureIsEnabled() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new CosmoCatController(cosmoCatService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/cosmo-cats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Murzik"));
    }
}
