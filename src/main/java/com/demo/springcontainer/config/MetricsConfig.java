package com.demo.springcontainer.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Metrics Configuration for monitoring and observability
 */
@Configuration
@Slf4j
public class MetricsConfig {

    /**
     * Custom metrics for DataSource monitoring
     */
    @Bean
    public MeterBinder dataSourceMetrics(DataSource dataSource) {
        return (MeterRegistry registry) -> {
            log.info("Registering DataSource metrics");
            // HikariCP automatically registers metrics when register-mbeans is true
            // Additional custom metrics can be added here if needed
        };
    }
}
