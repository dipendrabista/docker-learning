# Simple REST API - Spring Boot Docker Example 🚀☕

> **Project 1:** Docker fundamentals सिक्न को लागि basic Spring Boot REST API

## 🎯 **Learning Objectives:**

- Spring Boot application को Docker containerize गर्ने
- Dockerfile best practices सिक्ने
- Health checks र monitoring setup गर्ने
- Environment variables handle गर्ने
- Port mapping र networking समझने

---

## 🏗️ **Project Structure:**

```
📁 01-simple-rest-api/
├── 📁 src/
│   └── 📁 main/
│       ├── 📁 java/com/example/api/
│       │   ├── ApiApplication.java
│       │   ├── 📁 controller/
│       │   │   ├── UserController.java
│       │   │   └── HealthController.java
│       │   ├── 📁 model/
│       │   │   └── User.java
│       │   ├── 📁 repository/
│       │   │   └── UserRepository.java
│       │   └── 📁 service/
│       │       └── UserService.java
│       └── 📁 resources/
│           ├── application.yml
│           └── application-docker.yml
├── 📁 docker/
│   ├── Dockerfile
│   ├── Dockerfile.multi-stage
│   └── docker-compose.yml
├── pom.xml
├── run.sh
└── README.md
```

---

## 🚀 **Quick Start:**

### **1. Clone र Setup:**

```bash
cd examples/java-fullstack-projects/01-simple-rest-api
chmod +x run.sh
./run.sh
```

### **2. Manual Build र Run:**

```bash
# Maven build
mvn clean package

# Simple Docker build
docker build -f docker/Dockerfile -t simple-rest-api .

# Run container
docker run -p 8080:8080 simple-rest-api
```

### **3. Test API:**

```bash
# Health check
curl http://localhost:8080/health

# Get all users
curl http://localhost:8080/api/users

# Create user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}'
```

---

## 📝 **Core Files:**

### **Dockerfile (Basic):**

```dockerfile
# Basic Dockerfile for beginners
FROM eclipse-temurin:17-jre-alpine

# Add metadata
LABEL maintainer="your-email@example.com"
LABEL description="Simple Spring Boot REST API"

# Create app user (security best practice)
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR file
COPY target/simple-rest-api-*.jar app.jar

# Change ownership
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/health || exit 1

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### **Dockerfile.multi-stage (Advanced):**

```dockerfile
# Multi-stage build for production
FROM maven:3.9.6-eclipse-temurin-17 AS build

# Set working directory
WORKDIR /app

# Copy POM first (for better caching)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Production stage
FROM eclipse-temurin:17-jre-alpine AS production

# Install curl for health checks
RUN apk add --no-cache curl

# Create app user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/target/simple-rest-api-*.jar app.jar

# Change ownership
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/health || exit 1

# JVM optimization for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### **application.yml:**

```yaml
# Default configuration
spring:
  application:
    name: simple-rest-api

  # H2 Database configuration
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: password

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop
    show-sql: true

# Server configuration
server:
  port: 8080
  servlet:
    context-path: /

# Management endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always

# Logging
logging:
  level:
    com.example.api: DEBUG
    org.springframework.web: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"

---
# Docker-specific configuration
spring:
  config:
    activate:
      on-profile: docker

# Override for Docker environment
server:
  port: 8080

logging:
  level:
    root: INFO
    com.example.api: INFO
```

### **UserController.java:**

```java
package com.example.api.controller;

import com.example.api.model.User;
import com.example.api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            User savedUser = userService.saveUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
```

### **HealthController.java:**

```java
package com.example.api.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @Value("${spring.application.name}")
    private String applicationName;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", applicationName);
        health.put("timestamp", LocalDateTime.now());
        health.put("version", "1.0.0");

        return ResponseEntity.ok(health);
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("app", applicationName);
        info.put("description", "Simple Spring Boot REST API for Docker learning");
        info.put("version", "1.0.0");
        info.put("java.version", System.getProperty("java.version"));
        info.put("os.name", System.getProperty("os.name"));

        return ResponseEntity.ok(info);
    }
}
```

### **run.sh:**

```bash
#!/bin/bash

echo "🚀 Starting Simple REST API Docker Example..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Functions
print_step() {
    echo -e "${BLUE}➤ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker Desktop first."
    exit 1
fi

# Clean up previous runs
print_step "Cleaning up previous runs..."
docker stop simple-rest-api 2>/dev/null || true
docker rm simple-rest-api 2>/dev/null || true

# Build Maven project
print_step "Building Maven project..."
if mvn clean package -DskipTests; then
    print_success "Maven build completed"
else
    print_error "Maven build failed"
    exit 1
fi

# Build Docker image
print_step "Building Docker image..."
if docker build -f docker/Dockerfile -t simple-rest-api .; then
    print_success "Docker image built successfully"
else
    print_error "Docker build failed"
    exit 1
fi

# Run container
print_step "Starting container..."
if docker run -d --name simple-rest-api -p 8080:8080 simple-rest-api; then
    print_success "Container started successfully"
else
    print_error "Failed to start container"
    exit 1
fi

# Wait for application to start
print_step "Waiting for application to start..."
sleep 10

# Test health endpoint
print_step "Testing health endpoint..."
if curl -f http://localhost:8080/health > /dev/null 2>&1; then
    print_success "Application is healthy!"
else
    print_warning "Application might still be starting..."
fi

# Show useful commands
echo ""
echo -e "${GREEN}🎉 Application is running!${NC}"
echo ""
echo -e "${YELLOW}Useful commands:${NC}"
echo "📊 Health Check:    curl http://localhost:8080/health"
echo "ℹ️  Info:           curl http://localhost:8080/info"
echo "👥 Get Users:       curl http://localhost:8080/api/users"
echo "➕ Create User:     curl -X POST http://localhost:8080/api/users -H 'Content-Type: application/json' -d '{\"name\":\"John\",\"email\":\"john@example.com\"}'"
echo "🗄️  H2 Console:      http://localhost:8080/h2-console"
echo ""
echo -e "${YELLOW}Docker commands:${NC}"
echo "📋 Logs:            docker logs simple-rest-api"
echo "💻 Shell:           docker exec -it simple-rest-api sh"
echo "🛑 Stop:            docker stop simple-rest-api"
echo "🗑️  Remove:          docker rm simple-rest-api"
echo ""
echo -e "${BLUE}Press Ctrl+C to stop and cleanup${NC}"

# Trap Ctrl+C
trap 'echo ""; print_step "Stopping container..."; docker stop simple-rest-api; docker rm simple-rest-api; print_success "Cleanup completed"; exit 0' INT

# Follow logs
docker logs -f simple-rest-api
```

---

## 🔧 **Environment Variables:**

```bash
# Available environment variables
SPRING_PROFILES_ACTIVE=docker    # Activate Docker profile
JAVA_OPTS="-Xmx512m -Xms256m"   # JVM options
SERVER_PORT=8080                 # Application port
LOGGING_LEVEL_ROOT=INFO         # Logging level
```

### **Run with custom environment:**

```bash
docker run -d \
  --name simple-rest-api \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e JAVA_OPTS="-Xmx256m" \
  simple-rest-api
```

---

## 📊 **Monitoring र Health Checks:**

### **Health Endpoints:**

- **Health:** `GET /health`
- **Info:** `GET /info`
- **Metrics:** `GET /actuator/metrics`

### **Docker Health Check:**

```bash
# Manual health check
docker exec simple-rest-api curl -f http://localhost:8080/health

# Check container health status
docker inspect --format='{{.State.Health.Status}}' simple-rest-api
```

---

## 🧪 **Testing:**

### **API Testing:**

```bash
# 1. Create a user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Johnson","email":"alice@example.com"}'

# 2. Get all users
curl http://localhost:8080/api/users

# 3. Get specific user
curl http://localhost:8080/api/users/1

# 4. Update user
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Smith","email":"alice.smith@example.com"}'

# 5. Delete user
curl -X DELETE http://localhost:8080/api/users/1
```

### **Load Testing:**

```bash
# Simple load test with curl
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/users \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"User$i\",\"email\":\"user$i@example.com\"}" &
done
wait
```

---

## 🔍 **Troubleshooting:**

### **Common Issues:**

#### **1. Port already in use:**

```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>
```

#### **2. Container won't start:**

```bash
# Check container logs
docker logs simple-rest-api

# Check container status
docker ps -a
```

#### **3. Health check failing:**

```bash
# Test inside container
docker exec -it simple-rest-api sh
curl localhost:8080/health
```

#### **4. Maven build issues:**

```bash
# Clean Maven cache
mvn dependency:purge-local-repository

# Rebuild
mvn clean compile package
```

---

## 📚 **Next Steps:**

1. **Experiment with different base images:** Try `openjdk`, `adoptopenjdk`, `azul/zulu-openjdk`
2. **Add database persistence:** Replace H2 with PostgreSQL
3. **Implement logging:** Add structured logging with Logback
4. **Add security:** Implement JWT authentication
5. **Performance tuning:** Optimize JVM settings for containers

**Ready for Project 2? Move to `02-fullstack-todo` for Docker Compose! 🚀**

---

## 📖 **Learning Resources:**

- [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)
- [Docker Java Best Practices](https://docs.docker.com/language/java/build-images/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
