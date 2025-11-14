#!/bin/bash

# Docker Learning - Quick Start Script
echo "🐳 Docker Learning Quick Start"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_header() {
    echo -e "${BLUE}=== $1 ===${NC}"
}

# Check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed!"
        echo "Please install Docker Desktop from: https://www.docker.com/products/docker-desktop"
        exit 1
    fi
    
    if ! docker --version &> /dev/null; then
        print_error "Docker is not running!"
        echo "Please start Docker Desktop and try again."
        exit 1
    fi
    
    print_status "✅ Docker is installed and running"
}

# Check if Docker Compose is available
check_compose() {
    if ! docker compose version &> /dev/null && ! docker-compose --version &> /dev/null; then
        print_error "Docker Compose is not available!"
        exit 1
    fi
    print_status "✅ Docker Compose is available"
}

# Run Hello World example
run_hello_world() {
    print_header "Running Hello World Example"
    cd examples/hello-world
    
    if docker build -t docker-learning:hello-world .; then
        print_status "✅ Hello World image built"
        docker run --rm docker-learning:hello-world
    else
        print_error "❌ Failed to build Hello World"
    fi
    cd ../..
}

# Run Web App example
run_web_app() {
    print_header "Running Web App Example"
    cd examples/web-app
    
    if docker build -t docker-learning:web-app .; then
        print_status "✅ Web App image built"
        print_status "Starting web app on port 3000..."
        docker run -d --name docker-web-app -p 3000:3000 docker-learning:web-app
        
        sleep 2
        if curl -f http://localhost:3000/health > /dev/null 2>&1; then
            print_status "✅ Web app is running at http://localhost:3000"
            
            read -p "Press Enter to stop the web app..."
            docker stop docker-web-app > /dev/null
            docker rm docker-web-app > /dev/null
            print_status "Web app stopped"
        else
            print_warning "Web app might not be ready yet. Check manually at http://localhost:3000"
        fi
    else
        print_error "❌ Failed to build Web App"
    fi
    cd ../..
}

# Run Full Stack example
run_full_stack() {
    print_header "Running Full Stack Example"
    cd examples/docker-compose-stack
    
    print_status "Starting full stack application..."
    if docker compose up -d; then
        print_status "✅ Full stack application started"
        echo ""
        echo "🌐 Access points:"
        echo "  Frontend:  http://localhost"
        echo "  API:       http://localhost/api/health"
        echo "  Admin:     http://localhost:8080"
        echo ""
        
        read -p "Press Enter to stop the full stack application..."
        docker compose down
        print_status "Full stack application stopped"
    else
        print_error "❌ Failed to start full stack application"
    fi
    cd ../..
}

# Main menu
show_menu() {
    clear
    echo "🐳 Docker Learning Quick Start"
    echo ""
    echo "Choose an option:"
    echo "1) Run Hello World example"
    echo "2) Run Web App example"
    echo "3) Run Full Stack example"
    echo "4) Build all examples"
    echo "5) Clean up Docker resources"
    echo "6) Exit"
    echo ""
    read -p "Enter your choice (1-6): " choice
}

# Main execution
main() {
    # Change to script directory
    SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
    cd "$SCRIPT_DIR/.."
    
    # Check prerequisites
    check_docker
    check_compose
    
    while true; do
        show_menu
        
        case $choice in
            1)
                run_hello_world
                read -p "Press Enter to continue..."
                ;;
            2)
                run_web_app
                read -p "Press Enter to continue..."
                ;;
            3)
                run_full_stack
                read -p "Press Enter to continue..."
                ;;
            4)
                print_header "Building All Examples"
                ./scripts/build-all.sh
                read -p "Press Enter to continue..."
                ;;
            5)
                print_header "Cleaning Up"
                ./scripts/cleanup.sh
                read -p "Press Enter to continue..."
                ;;
            6)
                print_status "Thanks for using Docker Learning! 🎉"
                exit 0
                ;;
            *)
                print_error "Invalid option. Please try again."
                sleep 1
                ;;
        esac
    done
}

# Run main function
main
