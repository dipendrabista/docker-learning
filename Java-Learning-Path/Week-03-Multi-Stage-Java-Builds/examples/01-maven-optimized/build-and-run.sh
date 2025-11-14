#!/bin/bash

# Advanced Multi-Stage Build Demo
echo "🏗️ Advanced Multi-Stage Docker Build Demo"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
NC='\033[0m'

print_header() {
    echo -e "${PURPLE}========================================${NC}"
    echo -e "${PURPLE}$1${NC}"
    echo -e "${PURPLE}========================================${NC}"
}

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

# Build options
BUILD_TARGET=${1:-production}
SHOW_LAYERS=${2:-false}

print_header "Multi-Stage Build Configuration"
echo "Build Target: $BUILD_TARGET"
echo "Show Layers: $SHOW_LAYERS"
echo ""

# Clean up previous builds
print_step "Cleaning up previous builds..."
docker stop multi-stage-demo 2>/dev/null || true
docker rm multi-stage-demo 2>/dev/null || true
docker rmi multi-stage-demo:latest 2>/dev/null || true

# Show available build targets
print_step "Available build targets:"
echo "- dependencies: Only download dependencies"
echo "- build: Build the application"
echo "- test: Run tests and generate reports"
echo "- security-scan: Run security scans"
echo "- production: Full production build (default)"
echo ""

# Build with specified target
print_step "Building Docker image with target: $BUILD_TARGET"
if docker build --target $BUILD_TARGET -t multi-stage-demo:$BUILD_TARGET .; then
    print_success "Docker build completed for target: $BUILD_TARGET"
else
    print_error "Docker build failed"
    exit 1
fi

# Show image information
print_step "Image information:"
docker images multi-stage-demo:$BUILD_TARGET

# Show layer information if requested
if [ "$SHOW_LAYERS" = "true" ]; then
    print_step "Image layers:"
    docker history multi-stage-demo:$BUILD_TARGET
fi

# Run container only for production target
if [ "$BUILD_TARGET" = "production" ]; then
    print_step "Starting production container..."
    
    if docker run -d --name multi-stage-demo -p 8080:8080 multi-stage-demo:production; then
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
    
    echo ""
    
    # Test endpoints
    print_header "Testing Application Endpoints"
    
    echo -e "${YELLOW}🏠 Home endpoint:${NC}"
    curl -s http://localhost:8080/ | jq '.' 2>/dev/null || curl -s http://localhost:8080/
    
    echo ""
    echo -e "${YELLOW}🏗️ Build info:${NC}"
    curl -s http://localhost:8080/api/build-info | jq '.' 2>/dev/null || curl -s http://localhost:8080/api/build-info
    
    echo ""
    echo -e "${YELLOW}⚡ Performance info:${NC}"
    curl -s http://localhost:8080/api/performance | jq '.' 2>/dev/null || curl -s http://localhost:8080/api/performance
    
    echo ""
    echo -e "${YELLOW}🔒 Security info:${NC}"
    curl -s http://localhost:8080/api/security | jq '.' 2>/dev/null || curl -s http://localhost:8080/api/security
    
    echo ""
    echo -e "${YELLOW}🎯 Optimization info:${NC}"
    curl -s http://localhost:8080/api/optimization | jq '.' 2>/dev/null || curl -s http://localhost:8080/api/optimization
    
    echo ""
    print_header "Application is Running!"
    
    echo -e "${GREEN}🎉 Multi-Stage Build Demo is ready!${NC}"
    echo ""
    echo -e "${YELLOW}🌐 Available endpoints:${NC}"
    echo "🏠 Home:           http://localhost:8080/"
    echo "🏗️ Build Info:     http://localhost:8080/api/build-info"
    echo "⚡ Performance:    http://localhost:8080/api/performance"
    echo "🔒 Security:       http://localhost:8080/api/security"
    echo "🎯 Optimization:   http://localhost:8080/api/optimization"
    echo "❤️  Health:         http://localhost:8080/actuator/health"
    echo "📊 Metrics:        http://localhost:8080/actuator/metrics"
    echo ""
    echo -e "${YELLOW}📋 Container management:${NC}"
    echo "📋 Logs:           docker logs -f multi-stage-demo"
    echo "💻 Shell:          docker exec -it multi-stage-demo sh"
    echo "🛑 Stop:           docker stop multi-stage-demo"
    echo "🗑️  Remove:         docker rm multi-stage-demo"
    echo ""
    echo -e "${YELLOW}🔍 Reports available in container:${NC}"
    echo "📊 Coverage:       /app/reports/coverage/"
    echo "🔒 Security:       /app/reports/security/"
    echo ""
    
else
    print_success "Build completed for target: $BUILD_TARGET"
    echo ""
    echo -e "${YELLOW}💡 To run production build:${NC}"
    echo "./build-and-run.sh production"
    echo ""
    echo -e "${YELLOW}💡 To see image layers:${NC}"
    echo "./build-and-run.sh production true"
    echo ""
    echo -e "${YELLOW}💡 To build specific targets:${NC}"
    echo "./build-and-run.sh dependencies"
    echo "./build-and-run.sh build"
    echo "./build-and-run.sh test"
    echo "./build-and-run.sh security-scan"
fi

print_header "Multi-Stage Build Demo Complete!"
