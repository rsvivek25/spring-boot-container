# Deployment Guide for OpenShift

This guide explains how to push your image to a container registry and deploy to OpenShift.

## Option 1: Using OpenShift Internal Registry (Recommended)

### Step 1: Build and Tag the Image

```bash
# Build the JAR
mvn clean package

# Build the Docker image
docker build -t spring-container-demo:v1.0 .
```

### Step 2: Push to OpenShift Internal Registry

```bash
# Login to OpenShift
oc login <your-openshift-cluster-url>

# Create the project/namespace
oc new-project spring-demo

# Get the internal registry URL
REGISTRY=$(oc get route default-route -n openshift-image-registry -o jsonpath='{.spec.host}')

# Login to the registry
docker login -u $(oc whoami) -p $(oc whoami -t) $REGISTRY

# Tag the image for OpenShift registry
docker tag spring-container-demo:v1.0 $REGISTRY/spring-demo/spring-container-demo:v1.0

# Push the image
docker push $REGISTRY/spring-demo/spring-container-demo:v1.0
```

### Step 3: Update Deployment Manifest

Update the image reference in `k8s-deployment.yaml`:

```yaml
image: image-registry.openshift-image-registry.svc:5000/spring-demo/spring-container-demo:v1.0
imagePullPolicy: Always
```

### Step 4: Deploy

```bash
oc apply -f k8s-deployment.yaml
```

## Option 2: Using OpenShift BuildConfig (Easiest)

This method lets OpenShift build and manage the image for you:

```bash
# Create a new build
oc new-build --name=spring-container-demo \
  --binary \
  --strategy=docker \
  -n spring-demo

# Build the JAR first
mvn clean package

# Start the build from your local directory
oc start-build spring-container-demo \
  --from-dir=. \
  --follow \
  -n spring-demo

# Update deployment to use the built image
# Edit k8s-deployment.yaml and change image to:
# image: image-registry.openshift-image-registry.svc:5000/spring-demo/spring-container-demo:latest

# Deploy
oc apply -f k8s-deployment.yaml
```

## Option 3: Using External Registry (e.g., Docker Hub, Quay.io, Harbor)

### For Docker Hub:

```bash
# Build the image
docker build -t spring-container-demo:v1.0 .

# Tag for Docker Hub
docker tag spring-container-demo:v1.0 <your-dockerhub-username>/spring-container-demo:v1.0

# Login and push
docker login
docker push <your-dockerhub-username>/spring-container-demo:v1.0

# Update k8s-deployment.yaml:
# image: <your-dockerhub-username>/spring-container-demo:v1.0
```

### For Private Registry with Authentication:

```bash
# Create a pull secret in OpenShift
oc create secret docker-registry regcred \
  --docker-server=<your-registry-url> \
  --docker-username=<username> \
  --docker-password=<password> \
  --docker-email=<email> \
  -n spring-demo

# Add imagePullSecrets to deployment manifest:
spec:
  template:
    spec:
      imagePullSecrets:
      - name: regcred
      containers:
      - name: spring-app
        image: <your-registry>/spring-container-demo:v1.0
```

## Option 4: Local Testing (Development Only)

For local testing with Minikube or local OpenShift:

```bash
# Build the image directly in the cluster
eval $(minikube docker-env)  # For Minikube
# or
eval $(crc oc-env)           # For OpenShift Local (CRC)

# Build the image
docker build -t spring-container-demo:v1.0 .

# Update k8s-deployment.yaml:
# image: spring-container-demo:v1.0
# imagePullPolicy: Never
```

## Troubleshooting

### Error: "requested access to the resource is denied"

This means the image doesn't exist in the registry. Solutions:
1. Push the image to a registry (Options 1-3 above)
2. Use `imagePullPolicy: Never` for local images
3. Build the image in the cluster using BuildConfig

### Error: "ImagePullBackOff"

Check:
```bash
# Verify the image exists
oc get imagestream -n spring-demo

# Check pod events
oc describe pod <pod-name> -n spring-demo

# Verify image pull secrets
oc get secrets -n spring-demo
```

### Verify Deployment

```bash
# Check pods
oc get pods -n spring-demo

# Check logs
oc logs -f deployment/spring-app -n spring-demo

# Get route
oc get route spring-app-route -n spring-demo

# Test the application
curl http://<route-url>/actuator/health
```

## Quick Reference

```bash
# Complete workflow for OpenShift
mvn clean package
docker build -t spring-container-demo:v1.0 .
oc new-project spring-demo
oc new-build --binary --name=spring-container-demo -n spring-demo
oc start-build spring-container-demo --from-dir=. --follow -n spring-demo
oc apply -f k8s-deployment.yaml
oc get route -n spring-demo
```
