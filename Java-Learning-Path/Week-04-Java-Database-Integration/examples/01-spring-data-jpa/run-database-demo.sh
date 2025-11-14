#!/bin/bash

# Java Database Integration - Complete Demo
echo "🗄️ Java Database Integration Demo"

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_step() {
    echo -e "${BLUE}➤ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

# Clean up and start
print_step "Starting database integration demo..."
docker-compose down -v 2>/dev/null || true

# Build and start services
print_step "Building application..."
mvn clean package -DskipTests

print_step "Starting services..."
docker-compose up -d

# Wait for health check
print_step "Waiting for application to be ready..."
for i in {1..30}; do
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        print_success "Application is ready!"
        break
    fi
    echo -n "."
    sleep 2
done

# Demo API calls
print_step "Running database integration tests..."

echo ""
echo -e "${YELLOW}🏠 Application Info:${NC}"
curl -s http://localhost:8080/api/ | jq '.'

echo ""
echo -e "${YELLOW}👥 Creating test users:${NC}"
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}' | jq '.'

curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Smith","email":"jane@example.com"}' | jq '.'

echo ""
echo -e "${YELLOW}📝 Getting all users:${NC}"
curl -s http://localhost:8080/api/users | jq '.'

echo ""
echo -e "${YELLOW}📦 Creating orders:${NC}"
curl -s -X POST http://localhost:8080/api/users/1/orders \
  -H "Content-Type: application/json" \
  -d '{"productName":"Laptop","amount":999.99}' | jq '.'

curl -s -X POST http://localhost:8080/api/users/1/orders \
  -H "Content-Type: application/json" \
  -d '{"productName":"Mouse","amount":25.50}' | jq '.'

echo ""
echo -e "${YELLOW}🛒 User orders:${NC}"
curl -s http://localhost:8080/api/users/1/orders | jq '.'

echo ""
echo -e "${YELLOW}💰 Total order amount:${NC}"
curl -s http://localhost:8080/api/users/1/total-orders | jq '.'

echo ""
print_success "Database integration demo completed!"

echo ""
echo -e "${YELLOW}🌐 Available services:${NC}"
echo "Application:  http://localhost:8080/"
echo "pgAdmin:      http://localhost:5050/ (admin@example.com / admin)"
echo "Redis UI:     http://localhost:8081/"
echo ""
echo -e "${YELLOW}🛠️ Management:${NC}"
echo "docker-compose logs -f java-db-app"
echo "docker-compose down"
