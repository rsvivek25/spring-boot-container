package com.demo.springcontainer.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Health Indicator for application-specific health checks
 */
@Component
public class CustomHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        // Add custom health check logic here
        // For now, always return UP
        return Health.up()
                .withDetail("app", "Spring Container Demo")
                .withDetail("status", "Running")
                .build();
    }
}
