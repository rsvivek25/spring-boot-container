# Spring Container Demo Application

A comprehensive Spring Boot application demonstrating containerization and Kubernetes/OpenShift deployment best practices with embedded Tomcat, PostgreSQL integration, and full observability stack.

## Features

### 1. **Embedded Tomcat Server**
   - JAR packaging for easy deployment
   - Configurable access logs
   - Externalized Tomcat configuration

### 2. **Database Integration**
   - PostgreSQL database connectivity
   - HikariCP connection pooling
   - JPA/Hibernate ORM
   - Fully externalized database configuration

### 3. **Spring Profiles**
   - `dev` profile for development
   - `prod` profile for production
   - Profile-specific configurations

### 4. **Access Logs**
   - Configurable Tomcat access logs
   - Customizable log location and format
   - Log rotation support

### 5. **JVM Configuration**
   - Externalized JAVA_OPTS environment variable
   - Container-aware memory settings
   - GC logging enabled
   - Heap size management

### 6. **Health & Monitoring**
   - Spring Boot Actuator endpoints
   - Health checks (liveness/readiness probes)
   - Metrics with Micrometer
   - Prometheus integration
   - HikariCP connection pool monitoring

### 7. **Container & Kubernetes Support**
   - Multi-stage Dockerfile with JRE base (eclipse-temurin:17-jre)
   - Kubernetes/OpenShift deployment manifests
   - Non-root user for security
   - Health checks and probes configured
   - ConfigMaps and Secrets for configuration management

## Project Structure

```
spring-container-demo-app/
├── src/
│   └── main/
│       ├── java/com/demo/springcontainer/
│       │   ├── SpringContainerDemoApplication.java
│       │   ├── config/
│       │   │   ├── CustomHealthIndicator.java
│       │   │   ├── DatabaseHealthMonitor.java
│       │   │   └── MetricsConfig.java
│       │   ├── controller/
│       │   │   └── UserController.java
│       │   ├── dto/
│       │   │   └── UserDTO.java
│       │   ├── entity/
│       │   │   └── User.java
│       │   ├── repository/
│       │   │   └── UserRepository.java
│       │   └── service/
│       │       └── UserService.java
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           └── application-prod.yml
├── Dockerfile
├── docker-compose.yml
├── docker-entrypoint.sh
├── init-db.sql
├── .env.example
└── pom.xml
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- PostgreSQL (if running locally without Docker)

## Getting Started

### Option 1: Kubernetes/OpenShift Deployment (Recommended)

1. **Build the application JAR separately**
   ```bash
   cd spring-container-demo-app
   mvn clean package
   ```

2. **Build the Docker image**
   ```bash
   # The Dockerfile expects the JAR at target/spring-container-demo.jar
   docker build -t spring-container-demo:latest .
   ```

3. **Tag and push to your registry (for OpenShift)**
   ```bash
   # For OpenShift internal registry
   docker tag spring-container-demo:latest <your-registry>/spring-demo/spring-container-demo:latest
   docker push <your-registry>/spring-demo/spring-container-demo:latest
   
   # Or use OpenShift Build Config with binary build
   oc new-build --binary --name=spring-container-demo -l app=spring-container-demo
   oc start-build spring-container-demo --from-dir=. --follow
   ```

3. **Deploy to Kubernetes/OpenShift**
   ```bash
   # Deploy everything (development)
   kubectl apply -f k8s-deployment.yaml
   
   # Or for OpenShift CLI
   oc apply -f k8s-deployment.yaml
   
   # For production deployment
   kubectl apply -f k8s-deployment-prod.yaml
   ```

4. **Access the application**
   ```bash
   # Get the route (OpenShift)
   oc get route spring-app-route -n spring-demo
   
   # Or port-forward (Kubernetes)
   kubectl port-forward svc/spring-app-service 8080:8080 -n spring-demo
   
   # Access endpoints
   curl http://localhost:8080/actuator/health
   curl http://localhost:8080/api/users/ping
   ```

### Option 2: Local Development

1. **Start PostgreSQL**
   ```bash
   # Using Docker
   docker run -d --name postgres \
     -e POSTGRES_DB=springdemo_dev \
     -e POSTGRES_USER=postgres \
     -e POSTGRES_PASSWORD=postgres \
     -p 5432:5432 \
     postgres:16-alpine
   ```

2. **Create database and table**
   ```bash
   # Connect to PostgreSQL
   docker exec -i postgres psql -U postgres -d springdemo_dev < init-db.sql
   ```

3. **Build the application**
   ```bash
   mvn clean package
   ```

4. **Run the application**
   ```bash
   # With dev profile
   java -jar target/spring-container-demo.jar --spring.profiles.active=dev

   # With custom heap size
   java -Xms512m -Xmx1024m -jar target/spring-container-demo.jar
   ```

## Configuration

### Environment Variables

All configurations are externalized through environment variables:

#### JVM Settings
- `JAVA_OPTS`: Complete JVM options (default: `-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`)
  - Example: `"-Xms1g -Xmx2g -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError"`

#### Application Settings
- `SPRING_PROFILES_ACTIVE`: Active Spring profile (default: `dev`)
- `SERVER_PORT`: Application port (default: `8080`)

#### Database Settings
- `DB_URL`: Database URL
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password

#### HikariCP Settings
- `HIKARI_MIN_IDLE`: Minimum idle connections (default: `5`)
- `HIKARI_MAX_POOL_SIZE`: Maximum pool size (default: `10`)
- `HIKARI_CONNECTION_TIMEOUT`: Connection timeout in ms (default: `30000`)
- `HIKARI_IDLE_TIMEOUT`: Idle timeout in ms (default: `600000`)
- `HIKARI_MAX_LIFETIME`: Max lifetime in ms (default: `1800000`)

#### Logging Settings
- `LOG_LEVEL_ROOT`: Root log level (default: `INFO`)
- `LOG_LEVEL_APP`: Application log level (default: `INFO`)
- `ACCESS_LOG_ENABLED`: Enable access logs (default: `true`)
- `ACCESS_LOG_DIRECTORY`: Access log directory (default: `logs`)

#### Actuator Settings
- `ACTUATOR_ENDPOINTS`: Exposed endpoints (default: `health,info,metrics,prometheus,env`)
- `HEALTH_SHOW_DETAILS`: Show health details (default: `always`)

## API Endpoints

### User Management

#### Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "fullName": "Test User",
    "isActive": true
  }'
```

#### Get All Users
```bash
curl http://localhost:8080/api/users
```

#### Get User by ID
```bash
curl http://localhost:8080/api/users/1
```

#### Get User by Username
```bash
curl http://localhost:8080/api/users/username/testuser
```

#### Get Active Users
```bash
curl http://localhost:8080/api/users/active
```

#### Update User
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "username": "updateduser",
    "email": "updated@example.com",
    "fullName": "Updated User",
    "isActive": true
  }'
```

#### Delete User
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

#### Health Check
```bash
curl http://localhost:8080/api/users/ping
```

## Actuator Endpoints

### Health Endpoints
- **Overall Health**: `GET /actuator/health`
- **Liveness Probe**: `GET /actuator/health/liveness`
- **Readiness Probe**: `GET /actuator/health/readiness`

### Metrics Endpoints
- **All Metrics**: `GET /actuator/metrics`
- **JVM Memory**: `GET /actuator/metrics/jvm.memory.used`
- **HikariCP Active**: `GET /actuator/metrics/hikaricp.connections.active`
- **HikariCP Idle**: `GET /actuator/metrics/hikaricp.connections.idle`
- **HikariCP Total**: `GET /actuator/metrics/hikaricp.connections`
- **HTTP Requests**: `GET /actuator/metrics/http.server.requests`

### Monitoring Endpoints
- **Prometheus Metrics**: `GET /actuator/prometheus`
- **Environment**: `GET /actuator/env`
- **Info**: `GET /actuator/info`

### Example: Check HikariCP Connection Pool
```bash
# Active connections
curl http://localhost:8080/actuator/metrics/hikaricp.connections.active

# Idle connections
curl http://localhost:8080/actuator/metrics/hikaricp.connections.idle

# Total connections
curl http://localhost:8080/actuator/metrics/hikaricp.connections

# Connection timeout
curl http://localhost:8080/actuator/metrics/hikaricp.connections.timeout

# Connection creation time
curl http://localhost:8080/actuator/metrics/hikaricp.connections.creation
```

## Monitoring & Observability

The application provides comprehensive monitoring capabilities:

1. **JVM Metrics**: Memory usage, GC statistics, thread counts
2. **HikariCP Metrics**: Connection pool statistics
3. **Tomcat Metrics**: Request counts, error rates, response times
4. **Custom Metrics**: Application-specific metrics
5. **Health Indicators**: Database connectivity, custom health checks
6. **Access Logs**: HTTP request/response logs with customizable format

### Access Logs

Access logs are written to:
- **Dev Profile**: `./tomcat/logs/dev/`
- **Prod Profile**: `/var/log/spring-app/access/`

Log format includes:
- Client IP
- Request timestamp
- HTTP method and path
- Response status
- Response size
- Response time
- User agent

## Kubernetes/OpenShift Details

### JAVA_OPTS Configuration

The application uses an externalized `JAVA_OPTS` environment variable for JVM configuration. You can customize it in the deployment manifest:

```yaml
env:
- name: JAVA_OPTS
  value: "-Xms1g -Xmx2g -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

**Development Settings:**
```bash
JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

**Production Settings:**
```bash
JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs/heap_dump.hprof"
```

### Build Process

The Dockerfile uses a simple single-stage build and expects the JAR file to be pre-built:

```bash
# Step 1: Build the JAR file
mvn clean package

# Step 2: Build the Docker image
docker build -t spring-container-demo:latest .
```

### Run Container Locally (for testing)
```bash
docker run -d \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC" \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/springdemo_dev \
  -e DB_USERNAME=postgre on OpenShift

For production deployment on Kubernetes/OpenShift:

1. **Create production namespace**
   ```bash
   oc new-project spring-demo-prod
   # or
   kubectl create namespace spring-demo-prod
   ```

2. **Create production secrets**
   ```bash
   oc create secret generic spring-app-secret-prod \
     --from-literal=DB_URL=jdbc:postgresql://prod-db-host:5432/springdemo_prod \
     --from-literal=DB_USERNAME=prod_user \
     --from-literal=DB_PASSWORD=secure_password \
     -n spring-demo-prod
   ```

3. **Customize ConfigMap for production**
   Edit `k8s-deployment-prod.yaml` and adjust:
   - JAVA_OPTS for higher heap (e.g., `-Xms1g -Xmx2g`)
   - HikariCP pool size (e.g., max pool size: 50)
   - Log levels (ROOT: WARN, APP: INFO)
   - Resource limits

4. **Deploy to production**
   ```bash
   oc apply -f k8s-deployment-prod.yaml
   ```

5. **Configure autoscaling (optional)**
   ```bash
   oc autoscale deployment spring-app --min=3 --max=10 --cpu-percent=70 -n spring-demo-prod
   ```

6. **Monitor the deployment**
   ```bash
   oc get pods -n spring-demo-prod -w
   oc logs -f deployment/spring-app -n spring-demo-prod
2. **Set appropriate heap size**
   ```bash
   export HEAP_SIZE_MIN=1g
   export HEAP_SIZE_MAX=2g
   ```

3. **Configure production database**
   ```bash
   export DB_URL=jdbc:postgresql://prod-db-host:5432/springdemo_prod
   export DB_USERNAME=prod_user
   export DB_PASSWORD=secure_password
   ```

4. **Adjust connection pool**
   ```bash
   export HIKARI_MIN_IDLE=10
   export HIKARI_MAX_POOL_SIZE=50
   ```

5. **Set proper log levels**
   ```bash
   export LOG_LEVEL_ROOT=WARN
   export LOG_LEVEL_APP=INFO
   ```

## Troubleshooting

### Database Connection Issues
```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Test database connectivity
docker exec postgres pg_isready -U postgres

# Check application logs
docker logs spring-app | grep -i "hikari\|database"
```

### Memory Issues
```bash
# Check JVM memory usage
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# View GC logs
docker exec spring-app cat /app/logs/gc.log
```

### Connection Pool Issues
```bash
# Check HikariCP metrics
curl http://localhost:8080/actuator/metrics/hikaricp.connections.active
curl http://localhost:8080/actuator/metrics/hikaricp.connections.timeout

# Check database health
curl http://localhost:8080/actuator/health | jq '.components.db'
```

## Technology Stack

- **Spring Boot**: 3.2.1
- **Java**: 17
- **Database**: PostgreSQL 16
- **Connection Pool**: HikariCP
- **Build Tool**: Maven
- **Containerization**: Docker
- **Metrics**: Micrometer + Prometheus
- **Logging**: Logback

## License

This is a demonstration project for educational purposes.

## Contributing

This is a demo project. Feel free to use it as a reference for your own projects.

## Support

For issues or questions, please refer to the Spring Boot documentation:
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP)
