# Task 12: Docker Image and Container Lifecycle

## Dockerfile Overview

The application uses a multi-stage Docker build:
- **Stage 1 (build):** Uses `maven:3.9.6-eclipse-temurin-17` to compile and package the JAR
- **Stage 2 (runtime):** Uses `eclipse-temurin:17-jre-jammy` for a lightweight runtime image

## Docker Commands Reference

### Build the Image
```bash
docker build -t healthy-habit-tracker:1.0.0 .
```

### Tag the Image
```bash
docker tag healthy-habit-tracker:1.0.0 healthy-habit-tracker:latest
docker tag healthy-habit-tracker:1.0.0 yourdockerhub/healthy-habit-tracker:1.0.0
```

### Run the Container
```bash
docker run -d --name habit-tracker -p 8080:8080 healthy-habit-tracker:1.0.0
```

### Run with Environment Variable
```bash
docker run -d --name habit-tracker -p 9090:8080 -e APP_PORT=8080 healthy-habit-tracker:1.0.0
```

### View Running Containers
```bash
docker ps
```

### View Container Logs
```bash
docker logs habit-tracker
docker logs -f habit-tracker    # Follow logs
```

### Inspect Container
```bash
docker inspect habit-tracker
```

### Stop the Container
```bash
docker stop habit-tracker
```

### Restart the Container
```bash
docker restart habit-tracker
```

### Remove the Container
```bash
docker rm habit-tracker
docker rm -f habit-tracker    # Force remove running container
```

### View Image Details
```bash
docker images healthy-habit-tracker
docker image inspect healthy-habit-tracker:1.0.0
```

### Remove the Image
```bash
docker rmi healthy-habit-tracker:1.0.0
```

### Push to Docker Hub
```bash
docker login
docker push yourdockerhub/healthy-habit-tracker:1.0.0
```

## Complete Container Lifecycle

```
[Build Image] --> [Tag Image] --> [Run Container] --> [Inspect/Logs]
                                       |
                                       v
                              [Stop Container] --> [Restart Container]
                                       |
                                       v
                              [Remove Container] --> [Remove Image]
```

## Health Check

The Dockerfile includes a built-in health check:
```
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1
```

Verify health:
```bash
docker inspect --format='{{.State.Health.Status}}' habit-tracker
```
