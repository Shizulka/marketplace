package com.cosmocats.marketplace.featuretoggle;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    public FeatureToggleAspect(FeatureToggleService featureToggleService) {
        this.featureToggleService = featureToggleService;
    }

    @Around("@annotation(com.cosmocats.marketplace.featuretoggle.FeatureToggle)")
    public Object checkFeature(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        FeatureToggle toggle = AnnotatedElementUtils.findMergedAnnotation(method, FeatureToggle.class);

        if (toggle != null && !featureToggleService.isEnabled(toggle.value())) {
            throw new FeatureNotAvailableException(toggle.value());
        }
        return joinPoint.proceed();
    }
}
