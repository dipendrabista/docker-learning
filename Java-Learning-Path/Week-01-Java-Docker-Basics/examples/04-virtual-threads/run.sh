#!/bin/bash

# Java 21 Virtual Threads Demo
echo "🧵 Java 21 Virtual Threads Container Demo"

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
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

# Check Java version
print_step "Checking Java version for Virtual Threads support..."
java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
major_version=$(echo $java_version | cut -d'.' -f1)

if [[ $major_version -ge 21 ]]; then
    print_success "Java 21+ detected: $java_version (Virtual Threads supported)"
elif [[ $major_version -ge 19 ]]; then
    print_warning "Java $java_version detected. Virtual Threads available as preview feature"
else
    print_error "Java 21+ required for stable Virtual Threads. Found: $java_version"
    echo "Please upgrade to Java 21 or use --enable-preview flag for Java 19-20"
fi

# Compile Java files
print_step "Compiling Virtual Threads demo..."
if java_version=$(java -version 2>&1 | grep "version" | awk -F '"' '{print $2}'); then
    if [[ $java_version == 21* ]]; then
        compile_cmd="javac VirtualThreadsDemo.java"
    else
        compile_cmd="javac --enable-preview --release 21 VirtualThreadsDemo.java"
    fi
    
    if eval $compile_cmd; then
        print_success "Java compilation successful"
    else
        print_error "Java compilation failed"
        exit 1
    fi
else
    print_error "Could not determine Java version"
    exit 1
fi

# Build Docker image
print_step "Building Docker image with Java 21 Virtual Threads..."
if docker build -t virtual-threads-demo .; then
    print_success "Docker image built successfully"
else
    print_error "Docker build failed"
    exit 1
fi

# Run container
print_step "Running Java 21 Virtual Threads demo..."
echo ""
echo -e "${YELLOW}🎯 Virtual Threads Performance Demonstration:${NC}"
echo ""

# Run with performance monitoring
docker run --rm \
    --memory=1g \
    --cpus=2 \
    -e JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0" \
    virtual-threads-demo

echo ""
print_success "Virtual Threads demo completed!"

echo ""
echo -e "${YELLOW}📚 Key Concepts Demonstrated:${NC}"
echo "✅ Virtual Threads vs Platform Threads performance"
echo "✅ Structured Concurrency patterns"
echo "✅ Scoped Values for context propagation"
echo "✅ Virtual Threads with HTTP clients"
echo "✅ Concurrent task execution"
echo ""
echo -e "${YELLOW}🔧 Performance Benefits:${NC}"
echo "• Millions of virtual threads vs thousands of platform threads"
echo "• Reduced memory footprint"
echo "• Better resource utilization"
echo "• Simplified concurrent programming"
echo ""
echo -e "${YELLOW}🛠️ Additional Commands:${NC}"
echo "docker run -it --rm virtual-threads-demo sh       # Interactive shell"
echo "docker stats virtual-threads-demo                 # Monitor resources"
echo "docker logs virtual-threads-demo                  # View logs"
