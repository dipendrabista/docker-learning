# Modern Java 17+ Features Container
FROM eclipse-temurin:17-jre-alpine

# Add metadata
LABEL maintainer="java-senior-dev@example.com"
LABEL description="Modern Java 17+ Features Demo Container"
LABEL version="1.0"
LABEL java.version="17"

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
ENV CONTAINER_ENV=modern-java-17

# JVM optimizations for Java 17
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -XX:+UseStringDeduplication \
               -XX:+UnlockExperimentalVMOptions \
               -XX:+UseJVMCICompiler"

# Run the modern Java demo
CMD ["sh", "-c", "java $JAVA_OPTS ModernJavaDemo"]
