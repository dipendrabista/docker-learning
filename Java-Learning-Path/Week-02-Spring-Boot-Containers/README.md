# Week 2: Spring Boot Containers 🚀🍃

> **Goal:** Spring Boot applications को efficiently containerize गर्ने  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1 completion, Basic Spring Boot knowledge

## 🎯 **Learning Objectives**

By the end of this week, you'll be able to:
- ✅ Containerize Spring Boot applications efficiently
- ✅ Optimize Spring Boot Docker images
- ✅ Handle Spring Boot profiles in containers
- ✅ Implement health checks and monitoring
- ✅ Deploy Spring Boot apps with different databases

---

## 📚 **Day-by-Day Learning Plan**

### **Day 1: Spring Boot + Docker Fundamentals**
- Spring Boot containerization basics
- Creating fat JAR vs layered JARs
- Understanding Spring Boot Docker integration
- Basic Dockerfile for Spring Boot

### **Day 2: Spring Boot Profiles & Configuration**
- Environment-specific configurations
- Docker profiles (dev, test, prod)
- External configuration management
- Property injection in containers

### **Day 3: Spring Boot + Database Integration**
- Connecting to PostgreSQL in containers
- Database connection pooling
- Migration handling with Flyway/Liquibase
- Container networking for databases

### **Day 4: Spring Boot Actuator & Monitoring**
- Health checks implementation
- Metrics collection
- Graceful shutdown
- Container monitoring setup

### **Day 5: Spring Boot Layered JARs & Optimization**
- Spring Boot layered JAR features
- Advanced Docker optimization
- Memory and startup optimization
- Performance testing

### **Day 6-7: Complete Spring Boot Projects**
- REST API with PostgreSQL
- WebSocket application
- Microservice with service discovery
- Production-ready deployments

---

## 🛠️ **Project Structure**

```
📁 Week-02-Spring-Boot-Containers/
├── 📁 examples/
│   ├── 📁 01-simple-rest-api/        # Basic Spring Boot REST API
│   ├── 📁 02-database-integration/   # Spring Boot + PostgreSQL
│   ├── 📁 03-actuator-monitoring/    # Health checks & metrics
│   ├── 📁 04-layered-jar-demo/       # Layered JAR optimization
│   ├── 📁 05-microservice-demo/      # Service discovery
│   └── 📁 06-websocket-app/          # Real-time features
├── 📁 dockerfiles/
│   ├── Dockerfile.spring-boot        # Basic Spring Boot
│   ├── Dockerfile.layered            # Layered JAR approach
│   ├── Dockerfile.optimized          # Production optimized
│   └── Dockerfile.debug              # Development with debugging
├── 📁 docker-compose/
│   ├── docker-compose.dev.yml        # Development environment
│   ├── docker-compose.test.yml       # Testing environment
│   └── docker-compose.prod.yml       # Production environment
├── 📁 scripts/
│   ├── setup-spring-boot.sh          # Project setup
│   ├── build-and-test.sh             # Build automation
│   └── performance-test.sh           # Load testing
├── README.md
├── SPRING-BOOT-GUIDE.md
└── PERFORMANCE-OPTIMIZATION.md
```

---

## 🏗️ **Example 1: Simple REST API**

### **Spring Boot Application:**
```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@SpringBootApplication
@RestController
public class DemoApplication {

    @Value("${app.name:Spring Boot Demo}")
    private String appName;
    
    @Value("${app.version:1.0.0}")
    private String appVersion;
    
    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🚀 Welcome to " + appName);
        response.put("version", appVersion);
        response.put("profile", activeProfile);
        response.put("timestamp", LocalDateTime.now());
        response.put("javaVersion", System.getProperty("java.version"));
        response.put("containerized", true);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers() {
        List<Map<String, Object>> users = new ArrayList<>();
        
        Map<String, Object> user1 = new HashMap<>();
        user1.put("id", 1);
        user1.put("name", "John Doe");
        user1.put("email", "john@example.com");
        users.add(user1);
        
        Map<String, Object> user2 = new HashMap<>();
        user2.put("id", 2);
        user2.put("name", "Jane Smith");
        user2.put("email", "jane@example.com");
        users.add(user2);
        
        return ResponseEntity.ok(users);
    }

    @PostMapping("/api/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, String> user) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User created successfully");
        response.put("user", user);
        response.put("id", System.currentTimeMillis());
        response.put("createdAt", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/api/system")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> system = new HashMap<>();
        
        Runtime runtime = Runtime.getRuntime();
        system.put("availableProcessors", runtime.availableProcessors());
        system.put("maxMemory", runtime.maxMemory() / 1024 / 1024 + " MB");
        system.put("totalMemory", runtime.totalMemory() / 1024 / 1024 + " MB");
        system.put("freeMemory", runtime.freeMemory() / 1024 / 1024 + " MB");
        system.put("osName", System.getProperty("os.name"));
        system.put("osArch", System.getProperty("os.arch"));
        
        return ResponseEntity.ok(system);
    }
}
```

### **application.yml:**
```yaml
# Default configuration
app:
  name: Spring Boot Docker Demo
  version: 1.0.0

server:
  port: 8080
  servlet:
    context-path: /

spring:
  application:
    name: spring-boot-demo
  profiles:
    active: default

# Actuator configuration
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
      probes:
        enabled: true
  info:
    env:
      enabled: true

# Logging configuration
logging:
  level:
    com.example: DEBUG
    org.springframework.web: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

---
# Docker profile
spring:
  config:
    activate:
      on-profile: docker

app:
  name: Spring Boot Docker Demo (Containerized)

server:
  port: 8080

logging:
  level:
    root: INFO
    com.example: INFO

---
# Production profile
spring:
  config:
    activate:
      on-profile: production

app:
  name: Spring Boot Production API

server:
  port: 8080
  tomcat:
    max-threads: 200
    min-spare-threads: 20

logging:
  level:
    root: WARN
    com.example: INFO
  file:
    name: /app/logs/application.log
```

### **pom.xml:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.2</version>
        <relativePath/>
    </parent>
    
    <groupId>com.example</groupId>
    <artifactId>spring-boot-docker-demo</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>
    
    <name>Spring Boot Docker Demo</name>
    <description>Demo project for Spring Boot Docker containerization</description>
    
    <properties>
        <java.version>17</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- Micrometer for metrics -->
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-registry-prometheus</artifactId>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- Development tools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <layers>
                        <enabled>true</enabled>
                    </layers>
                    <excludes>
                        <exclude>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-devtools</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### **Optimized Dockerfile for Spring Boot:**
```dockerfile
# Multi-stage Spring Boot Dockerfile with layered JARs
FROM eclipse-temurin:17-jdk-alpine AS build

# Install Maven
RUN apk add --no-cache maven

# Set working directory
WORKDIR /app

# Copy POM and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build application with layered JAR
RUN mvn clean package -DskipTests

# Extract layers for better caching
RUN java -Djarmode=layertools -jar target/*.jar extract

# Production stage
FROM eclipse-temurin:17-jre-alpine AS production

# Install curl for health checks
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -g 1001 -S spring && \
    adduser -u 1001 -S spring -G spring

# Create app directory and logs directory
WORKDIR /app
RUN mkdir -p /app/logs && chown spring:spring /app/logs

# Copy layers in order of changing frequency (for better caching)
COPY --from=build --chown=spring:spring /app/dependencies/ ./
COPY --from=build --chown=spring:spring /app/spring-boot-loader/ ./
COPY --from=build --chown=spring:spring /app/snapshot-dependencies/ ./
COPY --from=build --chown=spring:spring /app/application/ ./

# Switch to non-root user
USER spring

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM optimization for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:+UseStringDeduplication \
               -Djava.security.egd=file:/dev/./urandom"

# Set Spring profile
ENV SPRING_PROFILES_ACTIVE=docker

# Run Spring Boot application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.JarLauncher"]
```

---

## 🏗️ **Example 2: Database Integration**

### **Entity Class:**
```java
package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;
    
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public User() {}
    
    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

### **Repository:**
```java
package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT u FROM User u WHERE u.createdAt >= CURRENT_DATE")
    List<User> findUsersCreatedToday();
    
    boolean existsByEmail(String email);
}
```

### **Service Layer:**
```java
package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public User saveUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists");
        }
        return userRepository.save(user);
    }
    
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));
        
        user.setName(userDetails.getName());
        if (!user.getEmail().equals(userDetails.getEmail()) && 
            userRepository.existsByEmail(userDetails.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        user.setEmail(userDetails.getEmail());
        
        return userRepository.save(user);
    }
    
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));
        userRepository.delete(user);
    }
    
    public List<User> searchUsers(String name) {
        return userRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<User> getTodaysUsers() {
        return userRepository.findUsersCreatedToday();
    }
}
```

### **Database Configuration (application-docker.yml):**
```yaml
spring:
  config:
    activate:
      on-profile: docker
      
  # Database configuration
  datasource:
    url: jdbc:postgresql://postgres:5432/spring_demo
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:password}
    driver-class-name: org.postgresql.Driver
    
    # Connection pool settings
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 20000
      idle-timeout: 300000
      max-lifetime: 1200000
      
  # JPA/Hibernate configuration
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
        
  # Flyway configuration
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

# Logging
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### **Docker Compose with PostgreSQL:**
```yaml
version: '3.8'

services:
  # Spring Boot Application
  spring-app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - DB_USERNAME=postgres
      - DB_PASSWORD=password
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - spring-network
    restart: unless-stopped
    
  # PostgreSQL Database
  postgres:
    image: postgres:15-alpine
    ports:
      - "5432:5432"
    environment:
      - POSTGRES_DB=spring_demo
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./docker/postgres/init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - spring-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5
    restart: unless-stopped

  # pgAdmin for database management
  pgadmin:
    image: dpage/pgadmin4:7
    ports:
      - "5050:80"
    environment:
      - PGADMIN_DEFAULT_EMAIL=admin@example.com
      - PGADMIN_DEFAULT_PASSWORD=admin
    volumes:
      - pgadmin_data:/var/lib/pgadmin
    networks:
      - spring-network
    depends_on:
      - postgres

volumes:
  postgres_data:
  pgadmin_data:

networks:
  spring-network:
    driver: bridge
```

---

## 🔧 **Build and Run Scripts**

### **build-and-test.sh:**
```bash
#!/bin/bash

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_step() {
    echo -e "${BLUE}➤ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker Desktop first."
    exit 1
fi

# Clean up previous runs
print_step "Cleaning up previous containers..."
docker-compose down -v 2>/dev/null || true

# Build the application
print_step "Building Spring Boot application..."
if mvn clean package -DskipTests; then
    print_success "Maven build completed"
else
    print_error "Maven build failed"
    exit 1
fi

# Build Docker image
print_step "Building Docker image..."
if docker build -t spring-boot-demo .; then
    print_success "Docker image built successfully"
else
    print_error "Docker build failed"
    exit 1
fi

# Start services with Docker Compose
print_step "Starting services with Docker Compose..."
if docker-compose up -d; then
    print_success "Services started successfully"
else
    print_error "Failed to start services"
    exit 1
fi

# Wait for application to start
print_step "Waiting for application to start..."
for i in {1..30}; do
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        print_success "Application is healthy!"
        break
    fi
    echo -n "."
    sleep 2
done

# Test API endpoints
print_step "Testing API endpoints..."

# Test home endpoint
if curl -f http://localhost:8080/ > /dev/null 2>&1; then
    print_success "Home endpoint working"
else
    print_warning "Home endpoint not responding"
fi

# Test users endpoint
if curl -f http://localhost:8080/api/users > /dev/null 2>&1; then
    print_success "Users endpoint working"
else
    print_warning "Users endpoint not responding"
fi

# Test health endpoint
if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    print_success "Health endpoint working"
else
    print_warning "Health endpoint not responding"
fi

# Show running containers
echo ""
echo -e "${YELLOW}Running containers:${NC}"
docker-compose ps

# Show useful URLs
echo ""
echo -e "${GREEN}🎉 Application is running!${NC}"
echo ""
echo -e "${YELLOW}Useful URLs:${NC}"
echo "🏠 Application:     http://localhost:8080"
echo "❤️  Health Check:    http://localhost:8080/actuator/health"
echo "📊 Metrics:         http://localhost:8080/actuator/metrics"
echo "👥 Users API:       http://localhost:8080/api/users"
echo "🗄️  pgAdmin:         http://localhost:5050 (admin@example.com / admin)"
echo ""
echo -e "${YELLOW}Test commands:${NC}"
echo "curl http://localhost:8080/"
echo "curl http://localhost:8080/api/users"
echo "curl -X POST http://localhost:8080/api/users -H 'Content-Type: application/json' -d '{\"name\":\"John Doe\",\"email\":\"john@example.com\"}'"
echo ""
echo -e "${BLUE}Logs: docker-compose logs -f spring-app${NC}"
echo -e "${BLUE}Stop: docker-compose down${NC}"
```

---

## 📈 **Performance Optimization**

### **JVM Tuning for Spring Boot Containers:**
```dockerfile
# Optimized JVM settings for Spring Boot
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:MaxGCPauseMillis=200 \
               -XX:+UseStringDeduplication \
               -XX:+OptimizeStringConcat \
               -Djava.security.egd=file:/dev/./urandom \
               -Dspring.backgroundpreinitializer.ignore=true"
```

### **Spring Boot Optimization:**
```yaml
# application-production.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        jdbc:
          batch_size: 25
        order_inserts: true
        order_updates: true
        connection:
          provider_disables_autocommit: true
          
server:
  tomcat:
    max-threads: 200
    min-spare-threads: 20
    max-connections: 8192
    accept-count: 100
    
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

---

## 🧪 **Week 2 Exercises**

### **Exercise 1: Profile Management**
1. Create different application profiles (dev, test, prod)
2. Configure environment-specific properties
3. Test profile switching in containers
4. Document configuration differences

### **Exercise 2: Database Performance**
1. Implement connection pooling optimization
2. Add database migrations with Flyway
3. Measure query performance
4. Compare different database configurations

### **Exercise 3: Monitoring Setup**
1. Implement custom health indicators
2. Add application metrics
3. Set up Prometheus metrics collection
4. Create basic performance dashboard

---

## 📊 **Week 2 Assessment**

### **Knowledge Check:**
- [ ] Can containerize Spring Boot applications efficiently
- [ ] Understands Spring Boot profiles in containers
- [ ] Can integrate databases with Spring Boot containers
- [ ] Knows monitoring and health check implementation
- [ ] Can optimize Spring Boot container performance

### **Practical Skills:**
- [ ] Built layered JAR Spring Boot containers
- [ ] Implemented database integration
- [ ] Set up monitoring and health checks
- [ ] Optimized container performance
- [ ] Created production-ready configurations

**Ready for Week 3? Let's explore multi-stage builds! 🚀**

---

## 📚 **Additional Resources**

- [Spring Boot Docker Documentation](https://spring.io/guides/gs/spring-boot-docker/)
- [Spring Boot Layered JARs](https://docs.spring.io/spring-boot/docs/current/reference/html/container-images.html#container-images.efficient-images.layering)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
