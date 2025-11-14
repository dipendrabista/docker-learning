#!/bin/bash

# Modern Java 17+ Features Demo
echo "🚀 Modern Java 17+ Features Container Demo"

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
print_step "Checking Java version..."
java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
if [[ $java_version == 17* ]]; then
    print_success "Java 17 detected: $java_version"
else
    print_warning "Java 17 recommended, found: $java_version"
fi

# Compile Java files
print_step "Compiling Modern Java 17+ features..."
if javac --enable-preview ModernJavaDemo.java; then
    print_success "Java compilation successful"
else
    print_error "Java compilation failed"
    exit 1
fi

# Build Docker image
print_step "Building Docker image with Java 17+ features..."
if docker build -t modern-java-demo .; then
    print_success "Docker image built successfully"
else
    print_error "Docker build failed"
    exit 1
fi

# Run container
print_step "Running Modern Java features demo..."
echo ""
echo -e "${YELLOW}🎯 Java 17+ Features Demonstration:${NC}"
echo ""

docker run --rm modern-java-demo

echo ""
print_success "Modern Java 17+ features demo completed!"

echo ""
echo -e "${YELLOW}📚 Key Features Demonstrated:${NC}"
echo "✅ Records - Immutable data carriers"
echo "✅ Pattern Matching - Enhanced instanceof and switch"
echo "✅ Sealed Classes - Restricted inheritance"
echo "✅ Text Blocks - Multi-line string literals"
echo "✅ Switch Expressions - Modern switch syntax"
echo "✅ Stream API Enhancements - takeWhile, dropWhile, teeing"
echo ""
echo -e "${YELLOW}🔧 Additional Commands:${NC}"
echo "docker run -it --rm modern-java-demo sh  # Interactive shell"
echo "docker images modern-java-demo            # Check image details"
