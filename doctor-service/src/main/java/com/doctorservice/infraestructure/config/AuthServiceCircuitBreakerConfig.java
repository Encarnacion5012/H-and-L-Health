package com.doctorservice.infraestructure.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.common.circuitbreaker.configuration.CircuitBreakerConfigCustomizer;
import io.grpc.StatusRuntimeException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthServiceCircuitBreakerConfig {

    @Bean
    public CircuitBreaker authServiceCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("auth-service");
    }

    @Bean
    public CircuitBreakerConfigCustomizer authServiceCircuitBreakerConfigCustomizer() {
        return CircuitBreakerConfigCustomizer.of(
                "auth-service",
                config -> config.recordException(AuthServiceCircuitBreakerConfig::isInfrastructureFailure)
        );
    }

    private static boolean isInfrastructureFailure(Throwable failure) {
        if (!(failure instanceof StatusRuntimeException statusFailure)) {
            return true;
        }

        return switch (statusFailure.getStatus().getCode()) {
            case UNAVAILABLE, DEADLINE_EXCEEDED, INTERNAL, RESOURCE_EXHAUSTED, UNKNOWN -> true;
            default -> false;
        };
    }
}
