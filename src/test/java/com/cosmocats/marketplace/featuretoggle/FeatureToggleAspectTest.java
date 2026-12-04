package com.cosmocats.marketplace.featuretoggle;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FeatureToggleAspectTest {

    private FeatureToggleService toggleService;
    private FeatureToggleAspect aspect;
    private ProceedingJoinPoint joinPoint;
    private MethodSignature signature;

    @BeforeEach
    void setUp() {
        toggleService = mock(FeatureToggleService.class);
        aspect = new FeatureToggleAspect(toggleService);
        joinPoint = mock(ProceedingJoinPoint.class);
        signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
    }

    @Test
    void checkFeatureShouldProceedWhenFlagIsEnabled() throws Throwable {
        when(signature.getMethod()).thenReturn(method("toggled"));
        when(toggleService.isEnabled("testFeature")).thenReturn(true);
        when(joinPoint.proceed()).thenReturn("result");

        Object result = aspect.checkFeature(joinPoint);

        assertThat(result).isEqualTo("result");
        verify(joinPoint).proceed();
    }

    @Test
    void checkFeatureShouldThrowAndSkipMethodWhenFlagIsDisabled() throws Throwable {
        when(signature.getMethod()).thenReturn(method("toggled"));
        when(toggleService.isEnabled("testFeature")).thenReturn(false);

        assertThatThrownBy(() -> aspect.checkFeature(joinPoint))
                .isInstanceOf(FeatureNotAvailableException.class)
                .hasMessageContaining("testFeature");
        verify(joinPoint, never()).proceed();
    }

    @Test
    void checkFeatureShouldProceedWithoutCheckWhenMethodHasNoAnnotation() throws Throwable {
        when(signature.getMethod()).thenReturn(method("plain"));
        when(joinPoint.proceed()).thenReturn("plain-result");

        Object result = aspect.checkFeature(joinPoint);

        assertThat(result).isEqualTo("plain-result");
        verifyNoInteractions(toggleService);
    }

    private static Method method(String name) {
        try {
            return Annotated.class.getDeclaredMethod(name);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    private static class Annotated {
        @FeatureToggle("testFeature")
        void toggled() {
        }

        void plain() {
        }
    }
}
