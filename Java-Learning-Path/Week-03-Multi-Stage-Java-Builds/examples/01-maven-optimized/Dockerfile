# Advanced Maven Multi-Stage Build with Optimization
# Stage 1: Dependencies Download
FROM maven:3.9.6-eclipse-temurin-17-alpine AS dependencies

# Create maven user for security
RUN addgroup -g 1001 -S maven && \
    adduser -u 1001 -S maven -G maven

# Set working directory
WORKDIR /app

# Copy only POM files for dependency resolution
COPY --chown=maven:maven pom.xml .

# Switch to maven user
USER maven

# Download dependencies (this layer will be cached)
RUN mvn dependency:go-offline -B

# Stage 2: Application Build
FROM dependencies AS build

# Copy source code
COPY --chown=maven:maven src ./src

# Build application
RUN mvn clean package -DskipTests -B

# Stage 3: Test (can run in parallel with build)
FROM build AS test

# Run tests with coverage
RUN mvn test -B
RUN mvn jacoco:report

# Stage 4: Security Scan
FROM build AS security-scan

# Switch to root for security tools installation
USER root
RUN apk add --no-cache git

# Switch back to maven user
USER maven

# Run security scans
RUN mvn org.owasp:dependency-check-maven:check -Psecurity || true

# Stage 5: Production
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

# Create necessary directories
RUN mkdir -p /app/logs /app/reports && \
    chown -R appuser:appgroup /app

# Copy JAR from build stage
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

# Copy test reports from test stage
COPY --from=test --chown=appuser:appgroup /app/target/site/jacoco /app/reports/coverage/ || true

# Copy security reports from security-scan stage
COPY --from=security-scan --chown=appuser:appgroup /app/target/dependency-check-report.html /app/reports/security/ || true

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

# Set application properties
ENV SPRING_PROFILES_ACTIVE=docker
ENV CONTAINER_ENV=multi-stage-production

# Use tini for proper signal handling
ENTRYPOINT ["/sbin/tini", "--"]

# Run application
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
