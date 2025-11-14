#!/bin/bash

# Spring Boot Docker Demo Runner
echo "🍃 Building and running Spring Boot Docker container..."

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
print_step "Cleaning up previous containers..."
docker stop spring-boot-demo 2>/dev/null || true
docker rm spring-boot-demo 2>/dev/null || true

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

# Run container
print_step "Starting Spring Boot container..."
if docker run -d --name spring-boot-demo -p 8080:8080 spring-boot-demo; then
    print_success "Container started successfully"
else
    print_error "Failed to start container"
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

echo ""
echo -e "${YELLOW}🏠 Home endpoint:${NC}"
curl -s http://localhost:8080/ | jq '.' || curl -s http://localhost:8080/

echo ""
echo -e "${YELLOW}👥 Users endpoint:${NC}"
curl -s http://localhost:8080/api/users | jq '.' || curl -s http://localhost:8080/api/users

echo ""
echo -e "${YELLOW}🖥️  System info:${NC}"
curl -s http://localhost:8080/api/system | jq '.' || curl -s http://localhost:8080/api/system

echo ""
echo -e "${YELLOW}❤️  Health check:${NC}"
curl -s http://localhost:8080/actuator/health | jq '.' || curl -s http://localhost:8080/actuator/health

# Show container information
echo ""
print_step "Container information:"
docker ps --filter "name=spring-boot-demo" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo -e "${GREEN}🎉 Spring Boot application is running!${NC}"
echo ""
echo -e "${YELLOW}🌐 Available endpoints:${NC}"
echo "🏠 Home:           http://localhost:8080/"
echo "👥 Users API:      http://localhost:8080/api/users"
echo "🖥️  System Info:    http://localhost:8080/api/system"
echo "❤️  Health Check:   http://localhost:8080/actuator/health"
echo "📊 Metrics:        http://localhost:8080/actuator/metrics"
echo "🔍 Prometheus:     http://localhost:8080/actuator/prometheus"
echo ""
echo -e "${YELLOW}🧪 Test commands:${NC}"
echo 'curl http://localhost:8080/'
echo 'curl http://localhost:8080/api/users'
echo 'curl -X POST http://localhost:8080/api/users -H "Content-Type: application/json" -d "{\"name\":\"Alice\",\"email\":\"alice@example.com\"}"'
echo 'curl http://localhost:8080/api/hello/YourName'
echo ""
echo -e "${YELLOW}🛠️  Management commands:${NC}"
echo "📋 Logs:           docker logs -f spring-boot-demo"
echo "💻 Shell access:   docker exec -it spring-boot-demo sh"
echo "🛑 Stop:           docker stop spring-boot-demo"
echo "🗑️  Remove:         docker rm spring-boot-demo"
echo ""
echo -e "${BLUE}Press Ctrl+C to stop and cleanup, or run: docker stop spring-boot-demo${NC}"

# Follow logs
trap 'echo ""; print_step "Stopping container..."; docker stop spring-boot-demo; docker rm spring-boot-demo; print_success "Cleanup completed"; exit 0' INT
docker logs -f spring-boot-demo
