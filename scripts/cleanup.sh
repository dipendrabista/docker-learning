#!/bin/bash

# Docker Learning - Cleanup Script
echo "🧹 Cleaning up Docker resources..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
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

# Stop all running containers
print_status "Stopping all running containers..."
docker stop $(docker ps -q) 2>/dev/null || print_warning "No running containers to stop"

# Remove all stopped containers
print_status "Removing stopped containers..."
docker container prune -f

# Remove unused images
print_status "Removing unused images..."
docker image prune -f

# Remove unused volumes
print_status "Removing unused volumes..."
docker volume prune -f

# Remove unused networks
print_status "Removing unused networks..."
docker network prune -f

# Remove docker-learning specific images (optional)
read -p "Remove docker-learning images? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    print_status "Removing docker-learning images..."
    docker rmi $(docker images | grep docker-learning | awk '{print $3}') 2>/dev/null || print_warning "No docker-learning images found"
fi

# System cleanup
print_status "Running system cleanup..."
docker system prune -f

# Show disk usage
print_status "Current Docker disk usage:"
docker system df

print_status "🎉 Cleanup completed!"

echo ""
echo "📊 Summary:"
echo "  • Stopped all running containers"
echo "  • Removed unused containers, images, volumes, and networks"
echo "  • Freed up Docker disk space"
