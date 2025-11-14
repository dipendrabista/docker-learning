#!/bin/bash

# Quick Test All Examples - Java Learning Path
echo "🧪 Testing all Java learning examples..."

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

# Track results
passed_tests=0
failed_tests=0

# Test function
test_example() {
    local name="$1"
    local command="$2"
    local dir="$3"
    
    print_step "Testing: $name"
    
    if [ -n "$dir" ]; then
        cd "$dir" || return 1
    fi
    
    if eval "$command" > /dev/null 2>&1; then
        print_success "$name - PASSED"
        ((passed_tests++))
    else
        print_error "$name - FAILED"
        ((failed_tests++))
    fi
    
    if [ -n "$dir" ]; then
        cd - > /dev/null || return 1
    fi
}

print_header "Testing Java Learning Path Examples"

# Test Week 1 Examples
print_step "Week 1: Java Docker Basics"

test_example "Hello World Compilation" \
    "javac HelloWorld.java" \
    "Week-01-Java-Docker-Basics/examples/01-hello-world"

test_example "Hello World Docker Build" \
    "docker build -t test-hello-world ." \
    "Week-01-Java-Docker-Basics/examples/01-hello-world"

test_example "Hello World Container Run" \
    "docker run --rm test-hello-world" \
    "Week-01-Java-Docker-Basics/examples/01-hello-world"

test_example "Calculator Compilation" \
    "javac Calculator.java" \
    "Week-01-Java-Docker-Basics/examples/02-calculator-app"

test_example "Calculator Docker Build" \
    "docker build -t test-calculator ." \
    "Week-01-Java-Docker-Basics/examples/02-calculator-app"

# Test Week 2 Examples
print_step "Week 2: Spring Boot Containers"

test_example "Spring Boot Maven Build" \
    "mvn clean package -DskipTests" \
    "Week-02-Spring-Boot-Containers/examples/01-simple-rest-api"

test_example "Spring Boot Docker Build" \
    "docker build -t test-spring-boot ." \
    "Week-02-Spring-Boot-Containers/examples/01-simple-rest-api"

# Test Week 3 Examples  
print_step "Week 3: Multi-Stage Java Builds"

test_example "Multi-Stage Dependencies Build" \
    "docker build --target dependencies -t test-multi-stage:deps ." \
    "Week-03-Multi-Stage-Java-Builds/examples/01-maven-optimized"

test_example "Multi-Stage Application Build" \
    "docker build --target build -t test-multi-stage:build ." \
    "Week-03-Multi-Stage-Java-Builds/examples/01-maven-optimized"

test_example "Multi-Stage Production Build" \
    "docker build --target production -t test-multi-stage:prod ." \
    "Week-03-Multi-Stage-Java-Builds/examples/01-maven-optimized"

# Clean up test images
print_step "Cleaning up test images..."
docker rmi test-hello-world test-calculator test-spring-boot test-multi-stage:deps test-multi-stage:build test-multi-stage:prod 2>/dev/null || true

# Results summary
print_header "Test Results Summary"
echo ""
echo -e "${GREEN}✅ Passed: $passed_tests${NC}"
echo -e "${RED}❌ Failed: $failed_tests${NC}"
echo -e "${BLUE}📊 Total:  $((passed_tests + failed_tests))${NC}"

if [ $failed_tests -eq 0 ]; then
    echo ""
    print_success "🎉 All tests passed! Your Java learning environment is ready!"
    echo ""
    echo -e "${YELLOW}🚀 Ready to start learning:${NC}"
    echo "./start-learning.sh"
else
    echo ""
    print_warning "Some tests failed. Please check:"
    echo "1. Java 17+ is installed"
    echo "2. Maven is installed"
    echo "3. Docker is running"
    echo "4. You have internet connectivity for downloads"
    echo ""
    echo -e "${YELLOW}🔧 Run diagnostics:${NC}"
    echo "./check-java-version.sh"
    echo "./test-docker-setup.sh"
fi

echo ""
print_header "Quick Test Complete!"
