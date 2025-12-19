# External Configuration Override Guide

This guide explains how to use external configuration files to override Spring Boot application settings at runtime using Kubernetes ConfigMaps.

## Configuration Loading Order

Spring Boot loads configuration in the following order (later sources override earlier ones):

1. **application.yml** (built into JAR)
2. **application-{profile}.yml** (e.g., application-dev.yml, built into JAR)
3. **External configuration** (mounted via ConfigMap)

Example: `default → dev → override`

## Option 1: Using ConfigMap Mounted as File (Recommended)

### Step 1: Create Override Configuration in Separate Repository

Create `application-override.yml` in your config repository:

```yaml
# application-override.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 8

logging:
  level:
    com.demo.springcontainer: INFO

server:
  tomcat:
    threads:
      max: 300
```

### Step 2: Create ConfigMap from File

```bash
# From your config repository
kubectl create configmap spring-app-override-config \
  --from-file=application-override.yml \
  -n spring-demo

# Or using OpenShift
oc create configmap spring-app-override-config \
  --from-file=application-override.yml \
  -n spring-demo
```

### Step 3: Update Deployment to Mount ConfigMap

The deployment is already configured in `k8s-deployment.yaml`:

- ConfigMap mounted at `/config/override/`
- `JAVA_OPTS` includes `-Dspring.config.additional-location=file:/config/override/`

### Step 4: Deploy

```bash
kubectl apply -f k8s-deployment.yaml
```

## Option 2: Using Multiple Spring Profiles

You can also use Spring's multi-profile feature:

### In JAVA_OPTS:
```yaml
env:
- name: JAVA_OPTS
  value: "-Xms512m -Xmx1024m -Dspring.profiles.active=dev,override"
```

### Create application-override.yml in ConfigMap:
```yaml
spring:
  config:
    activate:
      on-profile: override
  datasource:
    hikari:
      maximum-pool-size: 20
```

## Option 3: Using spring.config.import (Spring Boot 2.4+)

### In JAVA_OPTS:
```yaml
env:
- name: JAVA_OPTS
  value: "-Dspring.config.import=optional:file:/config/override/"
```

This will import all property files from the mounted directory.

## Complete Workflow Example

### 1. Separate Config Repository Structure

```
config-repository/
├── dev/
│   └── application-override.yml
├── staging/
│   └── application-override.yml
└── prod/
    └── application-override.yml
```

### 2. Create ConfigMap from Config Repository

```bash
# For dev environment
kubectl create configmap spring-app-override-config \
  --from-file=application-override.yml=./dev/application-override.yml \
  -n spring-demo

# For prod environment
kubectl create configmap spring-app-override-config \
  --from-file=application-override.yml=./prod/application-override.yml \
  -n spring-demo-prod
```

### 3. Update ConfigMap Without Redeploying

```bash
# Update the ConfigMap
kubectl create configmap spring-app-override-config \
  --from-file=application-override.yml \
  --dry-run=client -o yaml | kubectl apply -f - -n spring-demo

# Restart pods to pick up new configuration
kubectl rollout restart deployment/spring-app -n spring-demo
```

## Verification

### Check if override is loaded:

```bash
# Check environment endpoint
curl http://your-app-url/actuator/env

# Check specific property
curl http://your-app-url/actuator/env/spring.datasource.hikari.maximum-pool-size

# View mounted config in pod
kubectl exec -it <pod-name> -n spring-demo -- cat /config/override/application-override.yml
```

### Check logs for configuration loading:

```bash
kubectl logs deployment/spring-app -n spring-demo | grep -i "additional-location\|override"
```

## Property Priority Example

Given these configurations:

**application.yml** (built-in):
```yaml
server:
  tomcat:
    threads:
      max: 200
logging:
  level:
    root: INFO
```

**application-dev.yml** (built-in):
```yaml
logging:
  level:
    root: DEBUG
    com.demo.springcontainer: DEBUG
```

**application-override.yml** (ConfigMap):
```yaml
logging:
  level:
    com.demo.springcontainer: WARN
server:
  tomcat:
    threads:
      max: 300
```

**Final configuration** (dev profile with override):
```yaml
server:
  tomcat:
    threads:
      max: 300           # From override
logging:
  level:
    root: DEBUG          # From dev profile
    com.demo.springcontainer: WARN  # From override (highest priority)
```

## CI/CD Integration

### GitOps Workflow:

1. **Application Repository**: Contains code and base configuration
2. **Config Repository**: Contains environment-specific overrides
3. **Pipeline**:
   ```bash
   # Update ConfigMap from config repository
   kubectl create configmap spring-app-override-config \
     --from-file=application-override.yml=config-repo/dev/application-override.yml \
     --dry-run=client -o yaml | kubectl apply -f -
   
   # Rolling restart to pick up changes
   kubectl rollout restart deployment/spring-app -n spring-demo
   ```

## Advanced: Dynamic Refresh with Spring Cloud

For dynamic property refresh without restart, consider adding Spring Cloud Kubernetes:

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-kubernetes-client-config</artifactId>
</dependency>
```

Then properties can be refreshed automatically when ConfigMap changes.

## Security Considerations

For sensitive data, use Secrets instead of ConfigMaps:

```bash
# Create secret with override config
kubectl create secret generic spring-app-override-secret \
  --from-file=application-override.yml \
  -n spring-demo

# Mount as volume (same way as ConfigMap)
volumes:
- name: override-config
  secret:
    secretName: spring-app-override-secret
```

## Troubleshooting

### Configuration not being picked up:

1. Check mount path:
   ```bash
   kubectl exec -it <pod-name> -- ls -la /config/override/
   ```

2. Check JAVA_OPTS:
   ```bash
   kubectl exec -it <pod-name> -- env | grep JAVA_OPTS
   ```

3. Check Spring Boot logs:
   ```bash
   kubectl logs <pod-name> | grep -i "location\|Loading"
   ```

### ConfigMap updates not reflected:

ConfigMaps are eventually consistent. After updating:
```bash
kubectl rollout restart deployment/spring-app -n spring-demo
```

Or wait for pod recreation (may take several minutes).
