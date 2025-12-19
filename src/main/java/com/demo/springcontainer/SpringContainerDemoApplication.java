package com.demo.springcontainer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application
 * 
 * This application demonstrates:
 * - Embedded Tomcat server
 * - HikariCP connection pooling
 * - PostgreSQL database connectivity
 * - Spring profiles (dev, prod)
 * - Access logs configuration
 * - Actuator endpoints for health and monitoring
 * - Micrometer metrics including connection pool monitoring
 */
@SpringBootApplication
@EnableScheduling
public class SpringContainerDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringContainerDemoApplication.class, args);
    }
}
