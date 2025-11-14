#!/bin/bash

# Docker Learning - Build All Examples Script
echo "🐳 Building all Docker examples..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Change to script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/.."

print_status "Starting build process..."

# Build Hello World example
print_status "Building Hello World example..."
if cd examples/hello-world && docker build -t docker-learning:hello-world .; then
    print_status "✅ Hello World built successfully"
else
    print_error "❌ Failed to build Hello World"
fi
cd ../..

# Build Web App example
print_status "Building Web App example..."
if cd examples/web-app && docker build -t docker-learning:web-app .; then
    print_status "✅ Web App built successfully"
else
    print_error "❌ Failed to build Web App"
fi
cd ../..

# List built images
print_status "Built images:"
docker images | grep docker-learning

print_status "🎉 Build process completed!"

echo ""
echo "📝 Next steps:"
echo "  Run Hello World: docker run --rm docker-learning:hello-world"
echo "  Run Web App:     docker run --rm -p 3000:3000 docker-learning:web-app"
echo "  Full Stack:      cd examples/docker-compose-stack && docker-compose up"
