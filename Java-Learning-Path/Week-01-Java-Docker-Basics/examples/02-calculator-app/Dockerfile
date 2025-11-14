# Interactive Java Calculator Container
FROM eclipse-temurin:17-jre-alpine

# Install bash for better shell experience
RUN apk add --no-cache bash

# Create non-root user for security
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy compiled application
COPY Calculator.class .

# Change ownership to non-root user
RUN chown appuser:appgroup Calculator.class

# Switch to non-root user
USER appuser

# Set environment variables
ENV CONTAINER_ENV=docker-calculator
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run calculator with JVM optimizations
CMD ["sh", "-c", "java $JAVA_OPTS Calculator"]
