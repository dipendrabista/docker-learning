# Week 1: Java Docker Basics 🚀☕

> **Goal:** Java application containerization को fundamentals सिक्ने  
> **Duration:** 5-7 days  
> **Prerequisites:** Basic Java knowledge, IDE setup

## 🎯 **Learning Objectives**

By the end of this week, you'll be able to:

- ✅ Create Docker containers for Java applications
- ✅ Understand JVM behavior in containers
- ✅ Optimize Java container images
- ✅ Handle Java-specific container challenges
- ✅ Debug Java applications in containers

---

## 📚 **Day-by-Day Learning Plan**

### **Day 1: Java + Docker Fundamentals**

- Docker installation and verification
- Java containerization concepts
- JVM memory management in containers
- Basic Dockerfile for Java

### **Day 2: Simple Java Application**

- Create a basic console Java application
- Write optimized Dockerfile
- Build and run container
- Container debugging techniques

### **Day 3: JAR File Containerization**

- Package Java application as JAR
- Multi-stage build introduction
- Image size optimization
- Base image selection (OpenJDK vs Eclipse Temurin)

### **Day 4: JVM Tuning for Containers**

- Container-aware JVM settings
- Memory limits and heap sizing
- Garbage collection optimization
- Performance monitoring basics

### **Day 5: Java Application with Dependencies**

- Maven/Gradle project setup
- External libraries handling
- Layered Docker builds
- Dependency caching strategies

### **Day 6-7: Practice Projects & Review**

- Build multiple Java applications
- Experiment with different base images
- Performance comparison
- Best practices implementation

---

## 🛠️ **Project Structure**

```
📁 Week-01-Java-Docker-Basics/
├── 📁 examples/
│   ├── 📁 01-hello-world/           # Basic Java console app
│   ├── 📁 02-calculator-app/        # Simple calculator with input
│   ├── 📁 03-file-processor/        # File I/O operations
│   ├── 📁 04-maven-project/         # Maven-based project
│   └── 📁 05-gradle-project/        # Gradle-based project
├── 📁 dockerfiles/
│   ├── Dockerfile.basic             # Basic Java Dockerfile
│   ├── Dockerfile.optimized         # Optimized version
│   ├── Dockerfile.multi-stage       # Multi-stage build
│   └── Dockerfile.production        # Production-ready
├── 📁 scripts/
│   ├── setup.sh                     # Environment setup
│   ├── build-all.sh                 # Build all examples
│   └── benchmark.sh                 # Performance testing
├── README.md
├── EXERCISES.md
└── TROUBLESHOOTING.md
```

---

## 🏗️ **Example 1: Hello World Java App**

### **Java Code (HelloWorld.java):**

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("🚀 Hello from Java Container!");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("JVM Memory: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
        System.out.println("Available Processors: " + Runtime.getRuntime().availableProcessors());

        // Keep container running for testing
        if (args.length > 0 && args[0].equals("--keep-alive")) {
            try {
                Thread.sleep(300000); // 5 minutes
            } catch (InterruptedException e) {
                System.out.println("Application interrupted");
            }
        }
    }
}
```

### **Basic Dockerfile:**

```dockerfile
# Basic Dockerfile for Java application
FROM eclipse-temurin:17-jre-alpine

# Add metadata
LABEL maintainer="your-email@example.com"
LABEL description="Basic Java Hello World Container"
LABEL version="1.0"

# Create app directory
WORKDIR /app

# Copy compiled Java class
COPY HelloWorld.class .

# Run Java application
CMD ["java", "HelloWorld"]
```

### **Build and Run:**

```bash
# Compile Java
javac HelloWorld.java

# Build Docker image
docker build -t java-hello-world .

# Run container
docker run java-hello-world

# Run with keep-alive for testing
docker run java-hello-world java HelloWorld --keep-alive
```

---

## 🏗️ **Example 2: Calculator Application**

### **Java Code (Calculator.java):**

```java
import java.util.Scanner;

public class Calculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("🧮 Java Container Calculator");
        System.out.println("Container Info:");
        System.out.println("- Java Version: " + System.getProperty("java.version"));
        System.out.println("- OS: " + System.getProperty("os.name"));
        System.out.println("- Architecture: " + System.getProperty("os.arch"));
        System.out.println();

        while (true) {
            try {
                System.out.print("Enter first number (or 'quit'): ");
                String input = scanner.nextLine();

                if (input.equalsIgnoreCase("quit")) {
                    System.out.println("👋 Calculator shutting down...");
                    break;
                }

                double num1 = Double.parseDouble(input);

                System.out.print("Enter operator (+, -, *, /): ");
                String operator = scanner.nextLine();

                System.out.print("Enter second number: ");
                double num2 = Double.parseDouble(scanner.nextLine());

                double result = calculate(num1, num2, operator);
                System.out.println("Result: " + result);
                System.out.println();

            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid number format. Please try again.");
            } catch (ArithmeticException e) {
                System.out.println("❌ " + e.getMessage());
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static double calculate(double num1, double num2, String operator) {
        switch (operator) {
            case "+":
                return num1 + num2;
            case "-":
                return num1 - num2;
            case "*":
                return num1 * num2;
            case "/":
                if (num2 == 0) {
                    throw new ArithmeticException("Division by zero is not allowed");
                }
                return num1 / num2;
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }
}
```

### **Interactive Dockerfile:**

```dockerfile
# Interactive Java Calculator
FROM eclipse-temurin:17-jre-alpine

# Install bash for better shell experience
RUN apk add --no-cache bash

# Create non-root user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy compiled application
COPY Calculator.class .

# Change ownership
RUN chown appuser:appgroup Calculator.class

# Switch to non-root user
USER appuser

# Set environment variables for JVM
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run calculator with JVM optimizations
CMD ["sh", "-c", "java $JAVA_OPTS Calculator"]
```

---

## 🏗️ **Example 3: Maven Project**

### **pom.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>java-docker-demo</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>Java Docker Demo</name>
    <description>Demo project for Java containerization</description>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Logging -->
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>1.4.14</version>
        </dependency>

        <!-- JSON processing -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.16.1</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.1</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Maven Compiler Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.12.1</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>

            <!-- Maven Shade Plugin for fat JAR -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.5.1</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <createDependencyReducedPom>false</createDependencyReducedPom>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.example.Application</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <!-- Maven Surefire Plugin for tests -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.3</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### **Java Application (Application.java):**

```java
package com.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class Application {
    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        logger.info("🚀 Starting Java Docker Demo Application");

        // Log system information
        logSystemInfo();

        // Create sample data
        Map<String, Object> data = createSampleData();

        // Process data
        processData(data);

        logger.info("✅ Application completed successfully");
    }

    private static void logSystemInfo() {
        logger.info("System Information:");
        logger.info("- Java Version: {}", System.getProperty("java.version"));
        logger.info("- JVM Vendor: {}", System.getProperty("java.vendor"));
        logger.info("- OS: {} {}", System.getProperty("os.name"), System.getProperty("os.version"));
        logger.info("- Architecture: {}", System.getProperty("os.arch"));
        logger.info("- Available Processors: {}", Runtime.getRuntime().availableProcessors());
        logger.info("- Max Memory: {} MB", Runtime.getRuntime().maxMemory() / 1024 / 1024);
        logger.info("- Total Memory: {} MB", Runtime.getRuntime().totalMemory() / 1024 / 1024);
        logger.info("- Free Memory: {} MB", Runtime.getRuntime().freeMemory() / 1024 / 1024);
    }

    private static Map<String, Object> createSampleData() {
        logger.info("Creating sample data...");

        Map<String, Object> data = new HashMap<>();
        data.put("application", "Java Docker Demo");
        data.put("version", "1.0.0");
        data.put("timestamp", System.currentTimeMillis());
        data.put("environment", "container");

        Map<String, String> config = new HashMap<>();
        config.put("log.level", "INFO");
        config.put("app.mode", "demo");
        data.put("config", config);

        return data;
    }

    private static void processData(Map<String, Object> data) {
        try {
            logger.info("Processing data...");

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(data);

            logger.info("Data as JSON: {}", json);

            // Simulate some processing
            Thread.sleep(1000);

            logger.info("Data processing completed");

        } catch (Exception e) {
            logger.error("Error processing data: {}", e.getMessage(), e);
        }
    }
}
```

### **Multi-stage Dockerfile for Maven:**

```dockerfile
# Multi-stage Dockerfile for Maven project
FROM maven:3.9.6-eclipse-temurin-17 AS build

# Set working directory
WORKDIR /app

# Copy POM file first (for better caching)
COPY pom.xml .

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Production stage
FROM eclipse-temurin:17-jre-alpine AS production

# Install curl for health checks
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/target/*-shaded.jar app.jar

# Change ownership
RUN chown appuser:appgroup app.jar

# Switch to non-root user
USER appuser

# Expose port (if needed for future web apps)
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD java -cp app.jar com.example.HealthCheck || exit 1

# JVM optimization for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

---

## 🔧 **Build Scripts**

### **build-all.sh:**

```bash
#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_step() {
    echo -e "${BLUE}➤ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_step "Building all Java Docker examples..."

# Example 1: Hello World
print_step "Building Hello World example..."
cd examples/01-hello-world
javac HelloWorld.java
if docker build -t java-hello-world .; then
    print_success "Hello World image built"
else
    print_error "Hello World build failed"
    exit 1
fi
cd ../..

# Example 2: Calculator
print_step "Building Calculator example..."
cd examples/02-calculator-app
javac Calculator.java
if docker build -t java-calculator .; then
    print_success "Calculator image built"
else
    print_error "Calculator build failed"
    exit 1
fi
cd ../..

# Example 3: Maven Project
print_step "Building Maven project..."
cd examples/04-maven-project
if docker build -t java-maven-demo .; then
    print_success "Maven project built"
else
    print_error "Maven project build failed"
    exit 1
fi
cd ../..

print_success "All Java examples built successfully!"

# Show images
echo -e "${YELLOW}Built images:${NC}"
docker images | grep "java-"

echo ""
echo -e "${YELLOW}Test commands:${NC}"
echo "docker run java-hello-world"
echo "docker run -it java-calculator"
echo "docker run java-maven-demo"
```

---

## 🧪 **Exercises**

### **Exercise 1: Basic Containerization**

1. Create a Java program that reads environment variables
2. Build a Docker image for it
3. Run container with custom environment variables
4. Compare memory usage between different base images

### **Exercise 2: JVM Optimization**

1. Create a memory-intensive Java application
2. Build containers with different JVM settings
3. Monitor memory usage and performance
4. Document optimization findings

### **Exercise 3: Layered Builds**

1. Create a Java application with multiple dependencies
2. Optimize Dockerfile for better layer caching
3. Measure build time improvements
4. Document best practices

---

## 🔍 **Troubleshooting Guide**

### **Common Issues:**

#### **1. OutOfMemoryError in Container:**

```bash
# Check container memory limits
docker stats <container_name>

# Use container-aware JVM settings
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

#### **2. Slow container startup:**

```bash
# Use AppCDS for faster startup
java -Xshare:dump -cp app.jar
```

#### **3. Large image sizes:**

```bash
# Use alpine base images
FROM eclipse-temurin:17-jre-alpine

# Multi-stage builds
FROM maven:3.9.6-eclipse-temurin-17 AS build
# ... build steps
FROM eclipse-temurin:17-jre-alpine AS runtime
```

---

## 📈 **Week 1 Assessment**

### **Knowledge Check:**

- [ ] Can create Docker images for Java applications
- [ ] Understands JVM container behavior
- [ ] Can optimize image sizes
- [ ] Knows container debugging techniques
- [ ] Can handle Java-specific challenges

### **Practical Skills:**

- [ ] Built and ran 5 different Java containers
- [ ] Implemented multi-stage builds
- [ ] Optimized JVM settings for containers
- [ ] Successfully debugged container issues

**Ready for Week 2? Let's dive into Spring Boot containers! 🚀**

---

## 📚 **Additional Resources**

- [Java in Containers Best Practices](https://docs.oracle.com/en/java/javase/17/docs/)
- [Eclipse Temurin Docker Images](https://hub.docker.com/_/eclipse-temurin)
- [JVM Container Settings](https://docs.oracle.com/javase/9/gctuning/ergonomics.htm)
