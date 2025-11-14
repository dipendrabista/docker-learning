#!/bin/bash

# Java Container Learning Path - Quick Start
echo "🚀 Java Container Learning Path - Quick Start Guide"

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

# Welcome message
print_header "Welcome to Java Container Learning!"
echo ""
echo "This 12-week learning path will teach you everything about Java containerization:"
echo "🏗️  Docker fundamentals with Java"
echo "🍃 Spring Boot container optimization"
echo "⚡ Multi-stage builds and performance"
echo "🗄️  Database integration patterns"
echo "🌐 Full-stack development with containers"
echo "🔗 Microservices architecture"
echo "☸️  Kubernetes deployment"
echo "📊 Monitoring and observability"
echo "🚀 CI/CD automation"
echo "🏭 Production deployment strategies"
echo ""

# Check prerequisites
print_header "Checking Prerequisites"

all_good=true

# Check Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    print_success "Java found: $JAVA_VERSION"
else
    print_error "Java not found. Please install Java 17+"
    all_good=false
fi

# Check Maven
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version 2>&1 | head -n 1 | awk '{print $3}')
    print_success "Maven found: $MVN_VERSION"
else
    print_warning "Maven not found (recommended)"
fi

# Check Docker
if command -v docker &> /dev/null; then
    if docker info &> /dev/null; then
        DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
        print_success "Docker running: $DOCKER_VERSION"
    else
        print_error "Docker not running. Please start Docker Desktop"
        all_good=false
    fi
else
    print_error "Docker not found. Please install Docker Desktop"
    all_good=false
fi

if [ "$all_good" = false ]; then
    echo ""
    print_error "Please install missing prerequisites before continuing"
    exit 1
fi

echo ""

# Show learning path structure
print_header "Learning Path Structure"
echo ""
echo "📁 Week-01-Java-Docker-Basics/          ✅ Ready to start!"
echo "📁 Week-02-Spring-Boot-Containers/      ✅ Ready to start!"
echo "📁 Week-03-Multi-Stage-Java-Builds/     ✅ Ready to start!"
echo "📁 Week-04-Java-Database-Integration/   🔄 Template ready"
echo "📁 Week-05-Spring-Boot-Compose/         🔄 Template ready"
echo "📁 Week-06-Java-Microservices/          🔄 Template ready"
echo "📁 Week-07-Kubernetes-Java-Apps/        🔄 Template ready"
echo "📁 Week-08-Spring-Config-Management/    🔄 Template ready"
echo "📁 Week-09-Java-Monitoring-Observability/ 🔄 Template ready"
echo "📁 Week-10-CI-CD-Java-Pipeline/         🔄 Template ready"
echo "📁 Week-11-Production-Java-Deployment/  🔄 Template ready"
echo "📁 Week-12-Advanced-Java-DevOps/        🔄 Template ready"
echo ""

# Quick start options
print_header "Quick Start Options"
echo ""
echo "1️⃣  Start with Week 1 (Recommended for beginners)"
echo "2️⃣  Jump to Spring Boot (Week 2) if you know Docker basics"
echo "3️⃣  Try advanced builds (Week 3) if you're experienced"
echo "4️⃣  Run all examples to see what's available"
echo ""

read -p "Choose an option (1-4): " choice

case $choice in
    1)
        print_step "Starting Week 1: Java Docker Basics"
        cd Week-01-Java-Docker-Basics/examples/01-hello-world
        echo ""
        echo -e "${YELLOW}📚 Week 1 Learning Objectives:${NC}"
        echo "- Containerize basic Java applications"
        echo "- Understand JVM behavior in containers"
        echo "- Optimize Java container images"
        echo "- Debug Java applications in containers"
        echo ""
        echo -e "${BLUE}🚀 Let's start with Hello World:${NC}"
        ./run.sh
        ;;
        
    2)
        print_step "Starting Week 2: Spring Boot Containers"
        cd Week-02-Spring-Boot-Containers/examples/01-simple-rest-api
        echo ""
        echo -e "${YELLOW}📚 Week 2 Learning Objectives:${NC}"
        echo "- Containerize Spring Boot applications efficiently"
        echo "- Optimize Spring Boot Docker images"
        echo "- Handle Spring Boot profiles in containers"
        echo "- Implement health checks and monitoring"
        echo ""
        echo -e "${BLUE}🍃 Let's start with Spring Boot REST API:${NC}"
        ./run.sh
        ;;
        
    3)
        print_step "Starting Week 3: Multi-Stage Java Builds"
        cd Week-03-Multi-Stage-Java-Builds/examples/01-maven-optimized
        echo ""
        echo -e "${YELLOW}📚 Week 3 Learning Objectives:${NC}"
        echo "- Create efficient multi-stage Docker builds"
        echo "- Optimize build times and image sizes"
        echo "- Implement advanced caching strategies"
        echo "- Build production-ready optimized images"
        echo ""
        echo -e "${BLUE}🏗️ Let's start with advanced multi-stage builds:${NC}"
        ./build-and-run.sh
        ;;
        
    4)
        print_step "Running all available examples"
        echo ""
        echo -e "${YELLOW}Running Week 1 - Hello World:${NC}"
        cd Week-01-Java-Docker-Basics/examples/01-hello-world
        javac HelloWorld.java
        docker build -t java-hello-world .
        docker run --rm java-hello-world
        cd ../../..
        
        echo ""
        echo -e "${YELLOW}Running Week 1 - Calculator:${NC}"
        cd Week-01-Java-Docker-Basics/examples/02-calculator-app
        javac Calculator.java
        docker build -t java-calculator .
        echo "10\n+\n5\nquit" | docker run -i --rm java-calculator
        cd ../../..
        
        echo ""
        echo -e "${YELLOW}Testing Week 2 - Spring Boot (build only):${NC}"
        cd Week-02-Spring-Boot-Containers/examples/01-simple-rest-api
        mvn clean package -DskipTests
        docker build -t spring-boot-demo .
        print_success "Spring Boot image built successfully"
        cd ../../..
        
        echo ""
        echo -e "${YELLOW}Testing Week 3 - Multi-Stage (build only):${NC}"
        cd Week-03-Multi-Stage-Java-Builds/examples/01-maven-optimized
        docker build --target build -t multi-stage-demo:build .
        print_success "Multi-stage build completed"
        cd ../../..
        ;;
        
    *)
        print_warning "Invalid choice. Starting with Week 1..."
        cd Week-01-Java-Docker-Basics/examples/01-hello-world
        ./run.sh
        ;;
esac

echo ""
print_header "Next Steps"
echo ""
echo -e "${YELLOW}📚 Continue Learning:${NC}"
echo "1. Read the README.md in each week's folder"
echo "2. Complete the exercises in EXERCISES.md"
echo "3. Try different examples in the examples/ folder"
echo "4. Track your progress in learning-progress.md"
echo ""
echo -e "${YELLOW}🛠️ Useful Commands:${NC}"
echo "📋 Check environment:  ./check-java-version.sh"
echo "🧹 Clean Docker:       ./docker-cleanup.sh"
echo "🧪 Test Docker setup:  ./test-docker-setup.sh"
echo ""
echo -e "${YELLOW}📖 Documentation:${NC}"
echo "Each week has detailed README with:"
echo "- Day-by-day learning plans"
echo "- Complete working examples"
echo "- Exercises and projects"
echo "- Troubleshooting guides"
echo ""
echo -e "${GREEN}🎉 Happy Learning! Ready to become a Java Container Expert! 🚀☕${NC}"
