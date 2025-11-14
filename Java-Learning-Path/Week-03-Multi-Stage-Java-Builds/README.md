# Week 3: Multi-Stage Java Builds 🚀🏗️

> **Goal:** Advanced Docker multi-stage builds for Java applications  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-2 completion, Understanding of build tools

## 🎯 **Learning Objectives**

By the end of this week, you'll be able to:
- ✅ Create efficient multi-stage Docker builds for Java
- ✅ Optimize build times and image sizes
- ✅ Implement advanced caching strategies
- ✅ Build production-ready optimized images
- ✅ Handle complex build scenarios

---

## 📚 **Day-by-Day Learning Plan**

### **Day 1: Multi-Stage Build Fundamentals**
- Understanding multi-stage builds
- Basic Java multi-stage examples
- Build stage optimization
- Dependencies vs application layers

### **Day 2: Maven Multi-Stage Optimization**
- Advanced Maven multi-stage builds
- Dependency caching strategies
- Build time optimization
- Parallel build stages

### **Day 3: Gradle Multi-Stage Builds**
- Gradle-specific multi-stage patterns
- Gradle daemon in containers
- Build cache optimization
- Custom Gradle tasks

### **Day 4: Production Optimizations**
- Security hardening in builds
- Image size minimization
- Runtime optimization
- Multi-architecture builds

### **Day 5: Complex Build Scenarios**
- Monorepo builds
- Multi-module projects
- Custom base images
- Build-time testing

### **Day 6-7: Advanced Projects**
- Microservices build pipeline
- Frontend + Backend builds
- Custom build tools integration
- CI/CD pipeline optimization

---

## 🛠️ **Project Structure**

```
📁 Week-03-Multi-Stage-Java-Builds/
├── 📁 examples/
│   ├── 📁 01-basic-multi-stage/      # Simple multi-stage example
│   ├── 📁 02-maven-optimized/        # Maven build optimization
│   ├── 📁 03-gradle-advanced/        # Gradle multi-stage
│   ├── 📁 04-spring-boot-layers/     # Spring Boot layering
│   ├── 📁 05-microservices-build/    # Multi-service builds
│   └── 📁 06-monorepo-example/       # Monorepo build patterns
├── 📁 dockerfiles/
│   ├── Dockerfile.maven.basic        # Basic Maven multi-stage
│   ├── Dockerfile.maven.optimized    # Optimized Maven build
│   ├── Dockerfile.gradle.advanced    # Advanced Gradle build
│   ├── Dockerfile.production         # Production-ready build
│   └── Dockerfile.multi-arch         # Multi-architecture build
├── 📁 build-scripts/
│   ├── build-maven-project.sh        # Maven build automation
│   ├── build-gradle-project.sh       # Gradle build automation
│   ├── optimize-images.sh            # Image optimization
│   └── benchmark-builds.sh           # Build performance testing
├── 📁 ci-cd/
│   ├── github-actions-maven.yml      # GitHub Actions for Maven
│   ├── github-actions-gradle.yml     # GitHub Actions for Gradle
│   └── jenkins-pipeline.groovy       # Jenkins pipeline
├── README.md
├── BUILD-OPTIMIZATION-GUIDE.md
└── TROUBLESHOOTING.md
```

---

## 🏗️ **Example 1: Advanced Maven Multi-Stage Build**

### **Optimized Multi-Stage Dockerfile:**
```dockerfile
# Advanced Maven Multi-Stage Build with Optimization
# Build Stage 1: Dependencies
FROM maven:3.9.6-eclipse-temurin-17-alpine AS dependencies

# Create app user for security
RUN addgroup -g 1001 -S maven && \
    adduser -u 1001 -S maven -G maven

# Set working directory
WORKDIR /app

# Copy only POM files for dependency resolution
COPY --chown=maven:maven pom.xml .
COPY --chown=maven:maven */pom.xml ./*/

# Switch to maven user
USER maven

# Download dependencies (this layer will be cached)
RUN mvn dependency:go-offline -B

# Build Stage 2: Application Build
FROM dependencies AS build

# Copy source code
COPY --chown=maven:maven src ./src
COPY --chown=maven:maven */src ./*/src

# Build application
RUN mvn clean package -DskipTests -B

# Test Stage (Optional - can be run in parallel)
FROM build AS test

# Run tests
RUN mvn test -B

# Create test reports
RUN mvn jacoco:report

# Security Scan Stage
FROM build AS security-scan

# Install security scanning tools
USER root
RUN apk add --no-cache git

# Switch back to maven user
USER maven

# Run security scans (example with OWASP dependency check)
RUN mvn org.owasp:dependency-check-maven:check

# Production Stage
FROM eclipse-temurin:17-jre-alpine AS production

# Install required packages
RUN apk add --no-cache \
    curl \
    tini \
    && rm -rf /var/cache/apk/*

# Create application user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Create logs directory
RUN mkdir -p /app/logs && \
    chown appuser:appgroup /app/logs

# Copy JAR from build stage
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

# Copy any additional resources
COPY --from=build --chown=appuser:appgroup /app/target/classes/static /app/static/ || true

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM optimization for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:MaxGCPauseMillis=200 \
               -XX:+UseStringDeduplication \
               -XX:+OptimizeStringConcat \
               -Djava.security.egd=file:/dev/./urandom \
               -XX:+HeapDumpOnOutOfMemoryError \
               -XX:HeapDumpPath=/app/logs/"

# Use tini for proper signal handling
ENTRYPOINT ["/sbin/tini", "--"]

# Run application
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### **Multi-Module Maven Project (pom.xml):**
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
    <artifactId>multi-stage-demo</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    
    <modules>
        <module>common</module>
        <module>api</module>
        <module>service</module>
        <module>web</module>
    </modules>
    
    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        
        <!-- Plugin versions -->
        <maven-surefire-plugin.version>3.2.3</maven-surefire-plugin.version>
        <jacoco-maven-plugin.version>0.8.11</jacoco-maven-plugin.version>
        <maven-failsafe-plugin.version>3.2.3</maven-failsafe-plugin.version>
        <owasp-dependency-check.version>9.0.9</owasp-dependency-check.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <!-- Internal modules -->
            <dependency>
                <groupId>com.example</groupId>
                <artifactId>common</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.example</groupId>
                <artifactId>api</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.example</groupId>
                <artifactId>service</artifactId>
                <version>${project.version}</version>
            </dependency>
            
            <!-- External dependencies -->
            <dependency>
                <groupId>org.apache.commons</groupId>
                <artifactId>commons-lang3</artifactId>
                <version>3.14.0</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <build>
        <pluginManagement>
            <plugins>
                <!-- Surefire for unit tests -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                    <version>${maven-surefire-plugin.version}</version>
                    <configuration>
                        <excludes>
                            <exclude>**/*IntegrationTest.java</exclude>
                        </excludes>
                    </configuration>
                </plugin>
                
                <!-- Failsafe for integration tests -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-failsafe-plugin</artifactId>
                    <version>${maven-failsafe-plugin.version}</version>
                    <configuration>
                        <includes>
                            <include>**/*IntegrationTest.java</include>
                        </includes>
                    </configuration>
                    <executions>
                        <execution>
                            <goals>
                                <goal>integration-test</goal>
                                <goal>verify</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
                
                <!-- JaCoCo for code coverage -->
                <plugin>
                    <groupId>org.jacoco</groupId>
                    <artifactId>jacoco-maven-plugin</artifactId>
                    <version>${jacoco-maven-plugin.version}</version>
                    <executions>
                        <execution>
                            <goals>
                                <goal>prepare-agent</goal>
                            </goals>
                        </execution>
                        <execution>
                            <id>report</id>
                            <phase>test</phase>
                            <goals>
                                <goal>report</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
                
                <!-- OWASP Dependency Check -->
                <plugin>
                    <groupId>org.owasp</groupId>
                    <artifactId>dependency-check-maven</artifactId>
                    <version>${owasp-dependency-check.version}</version>
                    <configuration>
                        <failBuildOnCVSS>7</failBuildOnCVSS>
                        <suppressionFiles>
                            <suppressionFile>owasp-suppressions.xml</suppressionFile>
                        </suppressionFiles>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
    
    <profiles>
        <!-- Docker build profile -->
        <profile>
            <id>docker</id>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.jacoco</groupId>
                        <artifactId>jacoco-maven-plugin</artifactId>
                    </plugin>
                    <plugin>
                        <groupId>org.owasp</groupId>
                        <artifactId>dependency-check-maven</artifactId>
                    </plugin>
                </plugins>
            </build>
        </profile>
        
        <!-- Production build profile -->
        <profile>
            <id>production</id>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.apache.maven.plugins</groupId>
                        <artifactId>maven-surefire-plugin</artifactId>
                    </plugin>
                    <plugin>
                        <groupId>org.apache.maven.plugins</groupId>
                        <artifactId>maven-failsafe-plugin</artifactId>
                    </plugin>
                </plugins>
            </build>
        </profile>
    </profiles>
</project>
```

---

## 🏗️ **Example 2: Gradle Multi-Stage Build**

### **Advanced Gradle Multi-Stage Dockerfile:**
```dockerfile
# Advanced Gradle Multi-Stage Build
# Build Stage 1: Dependencies
FROM gradle:8.5-jdk17-alpine AS dependencies

# Create gradle user
USER root
RUN addgroup -g 1001 -S gradle-app && \
    adduser -u 1001 -S gradle-app -G gradle-app

# Set working directory
WORKDIR /app

# Copy Gradle files
COPY --chown=gradle-app:gradle-app gradle/ gradle/
COPY --chown=gradle-app:gradle-app gradlew .
COPY --chown=gradle-app:gradle-app build.gradle .
COPY --chown=gradle-app:gradle-app settings.gradle .
COPY --chown=gradle-app:gradle-app gradle.properties .

# Copy subproject build files
COPY --chown=gradle-app:gradle-app */build.gradle ./*/

# Switch to gradle user
USER gradle-app

# Download dependencies (cached layer)
RUN ./gradlew dependencies --no-daemon

# Build Stage 2: Application Build
FROM dependencies AS build

# Copy source code
COPY --chown=gradle-app:gradle-app src ./src
COPY --chown=gradle-app:gradle-app */src ./*/src

# Build application
RUN ./gradlew clean build -x test --no-daemon

# Test Stage
FROM build AS test

# Run tests with coverage
RUN ./gradlew test jacocoTestReport --no-daemon

# Static Analysis Stage
FROM build AS static-analysis

# Run static analysis
RUN ./gradlew checkstyleMain spotbugsMain pmdMain --no-daemon

# Production Stage
FROM eclipse-temurin:17-jre-alpine AS production

# Install required packages
RUN apk add --no-cache \
    curl \
    tini \
    && rm -rf /var/cache/apk/*

# Create application user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Create directories
RUN mkdir -p /app/logs /app/config && \
    chown -R appuser:appgroup /app

# Copy JAR from build stage
COPY --from=build --chown=appuser:appgroup /app/build/libs/*.jar app.jar

# Copy configuration files
COPY --from=build --chown=appuser:appgroup /app/src/main/resources/application*.yml /app/config/

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM optimization
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:+UseStringDeduplication \
               -Djava.security.egd=file:/dev/./urandom"

# Use tini for signal handling
ENTRYPOINT ["/sbin/tini", "--"]

# Run application
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### **Advanced Gradle Build Script (build.gradle):**
```gradle
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.2.2'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'jacoco'
    id 'checkstyle'
    id 'pmd'
    id 'com.github.spotbugs' version '6.0.7'
    id 'org.owasp.dependencycheck' version '9.0.9'
}

group = 'com.example'
version = '1.0.0'
sourceCompatibility = '17'

configurations {
    compileOnly {
        extendsFrom annotationProcessor
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    
    implementation 'io.micrometer:micrometer-registry-prometheus'
    implementation 'org.apache.commons:commons-lang3'
    
    runtimeOnly 'org.postgresql:postgresql'
    
    annotationProcessor 'org.springframework.boot:spring-boot-configuration-processor'
    
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testImplementation 'org.testcontainers:junit-jupiter'
    testImplementation 'org.testcontainers:postgresql'
}

// JaCoCo configuration
jacoco {
    toolVersion = "0.8.11"
}

jacocoTestReport {
    dependsOn test
    reports {
        xml.required = true
        html.required = true
    }
    finalizedBy jacocoTestCoverageVerification
}

jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = 0.80
            }
        }
    }
}

// Checkstyle configuration
checkstyle {
    toolVersion = '10.12.7'
    configFile = file("${rootDir}/config/checkstyle/checkstyle.xml")
}

// PMD configuration
pmd {
    consoleOutput = true
    toolVersion = "6.55.0"
    ruleSets = ["category/java/errorprone.xml", "category/java/bestpractices.xml"]
}

// SpotBugs configuration
spotbugs {
    toolVersion = '4.8.3'
    effort = 'max'
    reportLevel = 'medium'
}

// OWASP Dependency Check
dependencyCheck {
    failBuildOnCVSS = 7
    suppressionFile = 'owasp-suppressions.xml'
}

// Custom tasks
task dockerBuild(type: Exec) {
    description = 'Build Docker image'
    group = 'docker'
    
    commandLine 'docker', 'build', '-t', "${project.name}:${project.version}", '.'
    
    dependsOn build
}

task dockerRun(type: Exec) {
    description = 'Run Docker container'
    group = 'docker'
    
    commandLine 'docker', 'run', '-p', '8080:8080', "${project.name}:${project.version}"
    
    dependsOn dockerBuild
}

// Test configuration
test {
    useJUnitPlatform()
    finalizedBy jacocoTestReport
    
    testLogging {
        events "passed", "skipped", "failed"
        exceptionFormat "full"
    }
}

// Build optimization
tasks.withType(JavaCompile) {
    options.incremental = true
    options.fork = true
    options.forkOptions.jvmArgs = ['-Xmx1g']
}

// Parallel builds
gradle.startParameter.maxWorkerCount = Runtime.runtime.availableProcessors()

// Quality checks
check {
    dependsOn jacocoTestCoverageVerification, checkstyleMain, pmdMain, spotbugsMain
}

// Spring Boot configuration
springBoot {
    buildInfo()
}

// Create fat JAR
jar {
    enabled = false
    archiveClassifier = ''
}

bootJar {
    enabled = true
    archiveClassifier = ''
    layered {
        enabled = true
    }
}
```

---

## 🏗️ **Example 3: Microservices Multi-Stage Build**

### **Docker Compose for Multi-Service Build:**
```yaml
version: '3.8'

services:
  # User Service
  user-service:
    build:
      context: ./user-service
      dockerfile: Dockerfile.multi-stage
      target: production
      args:
        - BUILD_VERSION=${BUILD_VERSION:-latest}
    ports:
      - "8081:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVICE_NAME=user-service
    networks:
      - microservices-network
    depends_on:
      - postgres
      - redis

  # Product Service
  product-service:
    build:
      context: ./product-service
      dockerfile: Dockerfile.multi-stage
      target: production
      args:
        - BUILD_VERSION=${BUILD_VERSION:-latest}
    ports:
      - "8082:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVICE_NAME=product-service
    networks:
      - microservices-network
    depends_on:
      - postgres
      - redis

  # API Gateway
  api-gateway:
    build:
      context: ./api-gateway
      dockerfile: Dockerfile.multi-stage
      target: production
      args:
        - BUILD_VERSION=${BUILD_VERSION:-latest}
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVICE_NAME=api-gateway
    networks:
      - microservices-network
    depends_on:
      - user-service
      - product-service

  # PostgreSQL Database
  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=microservices_db
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - microservices-network

  # Redis Cache
  redis:
    image: redis:7-alpine
    networks:
      - microservices-network

volumes:
  postgres_data:

networks:
  microservices-network:
    driver: bridge
```

### **Build All Services Script:**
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

# Set build version
BUILD_VERSION=${1:-$(date +%Y%m%d-%H%M%S)}
export BUILD_VERSION

print_step "Building microservices with version: $BUILD_VERSION"

# Services to build
services=("user-service" "product-service" "api-gateway")

# Build each service
for service in "${services[@]}"; do
    print_step "Building $service..."
    
    cd "$service" || exit 1
    
    # Build with Maven
    if [ -f "pom.xml" ]; then
        if mvn clean package -DskipTests -B; then
            print_success "$service Maven build completed"
        else
            print_error "$service Maven build failed"
            exit 1
        fi
    fi
    
    # Build with Gradle
    if [ -f "build.gradle" ]; then
        if ./gradlew clean build -x test --no-daemon; then
            print_success "$service Gradle build completed"
        else
            print_error "$service Gradle build failed"
            exit 1
        fi
    fi
    
    # Build Docker image
    if docker build -f Dockerfile.multi-stage -t "$service:$BUILD_VERSION" .; then
        print_success "$service Docker image built"
    else
        print_error "$service Docker build failed"
        exit 1
    fi
    
    cd ..
done

# Build all services with Docker Compose
print_step "Building all services with Docker Compose..."
if docker-compose build; then
    print_success "All services built successfully"
else
    print_error "Docker Compose build failed"
    exit 1
fi

# Tag images for registry
print_step "Tagging images for registry..."
for service in "${services[@]}"; do
    docker tag "$service:$BUILD_VERSION" "myregistry/$service:$BUILD_VERSION"
    docker tag "$service:$BUILD_VERSION" "myregistry/$service:latest"
    print_success "$service tagged for registry"
done

print_success "Multi-stage build completed successfully!"

echo ""
echo -e "${YELLOW}Built images:${NC}"
docker images | grep -E "(user-service|product-service|api-gateway)"

echo ""
echo -e "${YELLOW}Start services:${NC}"
echo "docker-compose up -d"

echo ""
echo -e "${YELLOW}Push to registry:${NC}"
echo "docker-compose push"
```

---

## 🔧 **Build Optimization Techniques**

### **1. BuildKit Features:**
```dockerfile
# syntax=docker/dockerfile:1.4

# Use BuildKit features for better caching
FROM maven:3.9.6-eclipse-temurin-17-alpine AS dependencies

# Enable BuildKit cache mounts
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -B

# Build stage with cache mount
FROM dependencies AS build
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests -B
```

### **2. Multi-Architecture Builds:**
```bash
#!/bin/bash
# Multi-architecture build script

# Create buildx builder
docker buildx create --name multiarch-builder --use

# Build for multiple architectures
docker buildx build \
  --platform linux/amd64,linux/arm64 \
  --tag myregistry/app:latest \
  --push \
  .
```

### **3. Parallel Build Stages:**
```dockerfile
# Parallel test and security scan stages
FROM build AS test
RUN mvn test -B

FROM build AS security-scan
RUN mvn org.owasp:dependency-check-maven:check

# Combine results in final stage
FROM eclipse-temurin:17-jre-alpine AS production
COPY --from=build /app/target/*.jar app.jar
COPY --from=test /app/target/site/jacoco /reports/coverage/
COPY --from=security-scan /app/target/dependency-check-report.html /reports/security/
```

---

## 🧪 **Week 3 Exercises**

### **Exercise 1: Build Optimization**
1. Create a multi-stage build for a complex Java project
2. Implement dependency caching strategies
3. Measure and optimize build times
4. Document optimization techniques used

### **Exercise 2: Multi-Module Project**
1. Set up a multi-module Maven/Gradle project
2. Create optimized multi-stage builds
3. Implement parallel build stages
4. Test build reproducibility

### **Exercise 3: CI/CD Integration**
1. Create GitHub Actions workflow for multi-stage builds
2. Implement build caching in CI/CD
3. Set up multi-architecture builds
4. Add security scanning to build pipeline

---

## 📊 **Week 3 Assessment**

### **Knowledge Check:**
- [ ] Can create efficient multi-stage Docker builds
- [ ] Understands build optimization techniques
- [ ] Can implement advanced caching strategies
- [ ] Knows how to handle complex build scenarios
- [ ] Can integrate builds with CI/CD pipelines

### **Practical Skills:**
- [ ] Built optimized multi-stage Docker images
- [ ] Implemented dependency caching
- [ ] Created multi-architecture builds
- [ ] Set up automated build pipelines
- [ ] Optimized build performance

**Ready for Week 4? Let's dive into database integration! 🚀**

---

## 📚 **Additional Resources**

- [Docker Multi-Stage Builds](https://docs.docker.com/build/building/multi-stage/)
- [BuildKit Features](https://docs.docker.com/build/buildkit/)
- [Multi-Architecture Builds](https://docs.docker.com/build/building/multi-platform/)
