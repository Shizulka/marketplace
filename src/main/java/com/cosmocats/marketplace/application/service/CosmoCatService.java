package com.cosmocats.marketplace.application.service;

import com.cosmocats.marketplace.featuretoggle.FeatureToggle;
import com.cosmocats.marketplace.featuretoggle.FeatureToggleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatService {

    @FeatureToggle(FeatureToggleService.COSMO_CATS)
    public List<String> getCosmoCats() {
        return List.of("Murzik", "Luna", "Comet");
    }
}
