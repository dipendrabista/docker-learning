#!/bin/bash

# Java Database Integration - Complete Setup Script
echo "🗄️ Setting up Java Database Integration environment..."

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

# Check prerequisites
print_header "Checking Prerequisites"

if ! command -v docker &> /dev/null; then
    print_error "Docker not found. Please install Docker Desktop"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    print_error "Maven not found. Please install Maven"
    exit 1
fi

print_success "All prerequisites found"

# Clean up previous runs
print_step "Cleaning up previous containers..."
docker-compose down -v 2>/dev/null || true
docker volume prune -f

# Build the application
print_step "Building Spring Boot application..."
if mvn clean package -DskipTests; then
    print_success "Maven build completed"
else
    print_error "Maven build failed"
    exit 1
fi

# Start database first
print_step "Starting PostgreSQL database..."
docker-compose up -d postgres redis

# Wait for database to be ready
print_step "Waiting for database to be ready..."
for i in {1..30}; do
    if docker-compose exec -T postgres pg_isready -U postgres > /dev/null 2>&1; then
        print_success "Database is ready!"
        break
    fi
    echo -n "."
    sleep 2
done

# Start the application
print_step "Starting Spring Boot application..."
docker-compose up -d java-db-app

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

# Run database tests
print_header "Testing Database Integration"

print_step "Testing User CRUD operations..."

# Create users
echo "Creating test users..."
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}' | jq '.'

curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Smith","email":"jane@example.com"}' | jq '.'

echo ""
print_step "Retrieving all users..."
curl -s http://localhost:8080/api/users | jq '.'

echo ""
print_step "Creating orders..."
curl -s -X POST http://localhost:8080/api/users/1/orders \
  -H "Content-Type: application/json" \
  -d '{"productName":"Laptop","amount":999.99}' | jq '.'

curl -s -X POST http://localhost:8080/api/users/1/orders \
  -H "Content-Type: application/json" \
  -d '{"productName":"Mouse","amount":25.50}' | jq '.'

echo ""
print_step "Retrieving user orders..."
curl -s http://localhost:8080/api/users/1/orders | jq '.'

echo ""
print_step "Getting user total order amount..."
curl -s http://localhost:8080/api/users/1/total-orders | jq '.'

# Database monitoring
print_header "Database Monitoring Information"

echo ""
print_step "Database connections:"
docker-compose exec -T postgres psql -U postgres -d java_learning_db -c "SELECT count(*) as active_connections FROM pg_stat_activity WHERE state = 'active';"

echo ""
print_step "Table information:"
docker-compose exec -T postgres psql -U postgres -d java_learning_db -c "\dt"

echo ""
print_step "User count:"
docker-compose exec -T postgres psql -U postgres -d java_learning_db -c "SELECT COUNT(*) FROM users;"

echo ""
print_step "Order count:"
docker-compose exec -T postgres psql -U postgres -d java_learning_db -c "SELECT COUNT(*) FROM orders;"

# Show container status
print_header "Environment Status"
docker-compose ps

print_header "Database Integration Demo Complete!"

echo ""
echo -e "${GREEN}🎉 Java Database Integration is running!${NC}"
echo ""
echo -e "${YELLOW}🌐 Available endpoints:${NC}"
echo "🏠 Application:     http://localhost:8080/"
echo "👥 Users API:       http://localhost:8080/api/users"
echo "📦 Orders API:      http://localhost:8080/api/users/{id}/orders"
echo "❤️  Health Check:   http://localhost:8080/actuator/health"
echo "📊 Metrics:         http://localhost:8080/actuator/metrics"
echo "🗄️  pgAdmin:         http://localhost:5050 (admin@example.com / admin)"
echo ""
echo -e "${YELLOW}🧪 Test commands:${NC}"
echo 'curl http://localhost:8080/api/users'
echo 'curl -X POST http://localhost:8080/api/users -H "Content-Type: application/json" -d "{\"name\":\"Test User\",\"email\":\"test@example.com\"}"'
echo 'curl http://localhost:8080/api/users/1/orders'
echo ""
echo -e "${YELLOW}🛠️ Management commands:${NC}"
echo "📋 App Logs:        docker-compose logs -f java-db-app"
echo "🗄️  DB Logs:         docker-compose logs -f postgres"
echo "💻 DB Shell:        docker-compose exec postgres psql -U postgres -d java_learning_db"
echo "🛑 Stop All:        docker-compose down"
echo "🗑️  Clean:           docker-compose down -v"
echo ""
echo -e "${YELLOW}📊 Monitoring:${NC}"
echo "Connection Pool:    http://localhost:8080/actuator/metrics/hikaricp.connections"
echo "JPA Metrics:        http://localhost:8080/actuator/metrics/jpa"
echo ""
echo -e "${BLUE}Database learning environment is ready! 🗄️☕${NC}"
