# Basic Java Hello World Container
FROM eclipse-temurin:17-jre-alpine

# Add metadata
LABEL maintainer="java-learner@example.com"
LABEL description="Java Hello World Container Example"
LABEL version="1.0"

# Create app directory
WORKDIR /app

# Copy compiled Java class
COPY HelloWorld.class .

# Set environment variable to indicate container
ENV CONTAINER_ENV=docker

# Run Java application
CMD ["java", "HelloWorld"]
