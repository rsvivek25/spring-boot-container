package com.demo.springcontainer.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Database Health Monitor
 * Periodically checks database connectivity
 */
@Configuration
@Slf4j
public class DatabaseHealthMonitor {

    private final DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    public DatabaseHealthMonitor(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Check database connectivity every 5 minutes
     */
    @Scheduled(fixedDelay = 300000, initialDelay = 60000)
    public void checkDatabaseHealth() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(5)) {
                log.debug("Database connection is healthy: {}", datasourceUrl);
            } else {
                log.warn("Database connection validation failed: {}", datasourceUrl);
            }
        } catch (SQLException e) {
            log.error("Failed to check database health: {}", e.getMessage());
        }
    }
}
