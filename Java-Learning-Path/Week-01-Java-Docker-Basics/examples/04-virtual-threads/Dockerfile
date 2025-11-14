# Java 21 Virtual Threads Container
FROM eclipse-temurin:21-jre-alpine

# Add metadata
LABEL maintainer="java-senior-dev@example.com"
LABEL description="Java 21 Virtual Threads Demo Container"
LABEL version="1.0"
LABEL java.version="21"

# Create non-root user
RUN addgroup -g 1001 -S javagroup && \
    adduser -u 1001 -S javauser -G javagroup

# Set working directory
WORKDIR /app

# Copy compiled Java classes
COPY *.class .

# Change ownership
RUN chown -R javauser:javagroup /app

# Switch to non-root user
USER javauser

# Set environment variable to indicate container
ENV CONTAINER_ENV=virtual-threads-java-21

# JVM optimizations for Java 21 Virtual Threads
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:+UseStringDeduplication \
               -XX:+UnlockExperimentalVMOptions \
               --enable-preview"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD java --version || exit 1

# Run the virtual threads demo
CMD ["sh", "-c", "java $JAVA_OPTS VirtualThreadsDemo"]
