# Dockerfile for Spring Boot Application
# Simple single-stage build - JAR file should be pre-built
FROM eclipse-temurin:17-jre-jammy

# Set environment variables for externalization
ENV JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0}" \
    SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-dev}" \
    SERVER_PORT="${SERVER_PORT:-8080}"

# Create application user (non-root for security)
RUN groupadd -r spring && useradd -r -g spring spring

# Create application directory and log directories
RUN mkdir -p /app /app/logs /app/tomcat/logs && \
    chown -R spring:spring /app

WORKDIR /app

# Copy the pre-built JAR file from target directory
# Build the JAR separately using: mvn clean package
COPY target/spring-container-demo.jar app.jar
RUN chown spring:spring /app/app.jar

# Switch to non-root user
USER spring

# Expose application port
EXPOSE ${SERVER_PORT}

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:${SERVER_PORT}/actuator/health || exit 1

# Run the application with externalized JAVA_OPTS
CMD java ${JAVA_OPTS} -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} -jar /app/app.jar
