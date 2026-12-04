package com.cosmocats.marketplace.featuretoggle;

import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.Environment;

import java.util.Map;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class FeatureToggleConfig {

    public static final String PREFIX = "feature";

    @Bean
    public FeatureToggleProperties featureToggleProperties(Environment environment) {
        Map<String, FeatureFlag> flags = Binder.get(environment)
                .bind(PREFIX, Bindable.mapOf(String.class, FeatureFlag.class))
                .orElseGet(Map::of);
        return new FeatureToggleProperties(flags);
    }
}
