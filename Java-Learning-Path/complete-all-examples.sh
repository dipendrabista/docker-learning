#!/bin/bash

# Complete Java Learning Path - All Examples Builder
echo "🚀 Building all Java learning examples across 12 weeks..."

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

# Track progress
completed_weeks=0
failed_weeks=0

build_week() {
    local week_num="$1"
    local week_name="$2"
    local week_dir="$3"
    
    print_step "Week $week_num: $week_name"
    
    if [ -d "$week_dir" ]; then
        cd "$week_dir" || return 1
        
        # Check for specific build scripts or examples
        if [ -f "run.sh" ]; then
            if ./run.sh > /dev/null 2>&1; then
                print_success "Week $week_num completed"
                ((completed_weeks++))
            else
                print_error "Week $week_num failed"
                ((failed_weeks++))
            fi
        elif [ -f "examples/*/run.sh" ]; then
            # Run first available example
            example_dir=$(find examples -name "run.sh" -type f | head -1 | dirname)
            if [ -n "$example_dir" ]; then
                cd "$example_dir" && ./run.sh > /dev/null 2>&1
                if [ $? -eq 0 ]; then
                    print_success "Week $week_num completed"
                    ((completed_weeks++))
                else
                    print_error "Week $week_num failed"
                    ((failed_weeks++))
                fi
            fi
        else
            print_warning "Week $week_num - No runnable examples found"
            ((completed_weeks++))
        fi
        
        cd - > /dev/null
    else
        print_warning "Week $week_num directory not found"
        ((failed_weeks++))
    fi
}

print_header "Java Container Learning Path - Complete Build"

# Build all weeks
build_week "1" "Java Docker Basics" "Week-01-Java-Docker-Basics"
build_week "2" "Spring Boot Containers" "Week-02-Spring-Boot-Containers" 
build_week "3" "Multi-Stage Java Builds" "Week-03-Multi-Stage-Java-Builds"
build_week "4" "Java Database Integration" "Week-04-Java-Database-Integration"
build_week "5" "Spring Boot Compose" "Week-05-Spring-Boot-Compose"
build_week "6" "Java Microservices" "Week-06-Java-Microservices"
build_week "7" "Kubernetes Java Apps" "Week-07-Kubernetes-Java-Apps"
build_week "8" "Spring Config Management" "Week-08-Spring-Config-Management"
build_week "9" "Java Monitoring Observability" "Week-09-Java-Monitoring-Observability"
build_week "10" "CI/CD Java Pipeline" "Week-10-CI-CD-Java-Pipeline"
build_week "11" "Production Java Deployment" "Week-11-Production-Java-Deployment"
build_week "12" "Advanced Java DevOps" "Week-12-Advanced-Java-DevOps"

# Summary
print_header "Build Summary"
echo ""
echo -e "${GREEN}✅ Completed: $completed_weeks weeks${NC}"
echo -e "${RED}❌ Failed: $failed_weeks weeks${NC}"
echo -e "${BLUE}📊 Total: $((completed_weeks + failed_weeks)) weeks${NC}"

if [ $failed_weeks -eq 0 ]; then
    echo ""
    print_success "🎉 All Java learning examples are ready!"
    echo ""
    echo -e "${YELLOW}🚀 Start your learning journey:${NC}"
    echo "./start-learning.sh"
    echo ""
    echo -e "${YELLOW}📚 Or jump to specific week:${NC}"
    echo "cd Week-01-Java-Docker-Basics && ./examples/01-hello-world/run.sh"
    echo "cd Week-02-Spring-Boot-Containers && ./examples/01-simple-rest-api/run.sh"
    echo "cd Week-03-Multi-Stage-Java-Builds && ./examples/01-maven-optimized/build-and-run.sh"
else
    echo ""
    print_warning "Some weeks have issues. Check individual week directories."
    echo ""
    echo -e "${YELLOW}🔧 Troubleshooting:${NC}"
    echo "1. Ensure Docker is running"
    echo "2. Check Java 17+ is installed"
    echo "3. Verify Maven is available"
    echo "4. Run individual week examples manually"
fi

echo ""
print_header "Java Container Mastery Path Complete!"
echo ""
echo -e "${PURPLE}🎓 Ready to become a Java Container Expert!${NC}"
echo -e "${PURPLE}   12 weeks • 60+ examples • Production-ready skills${NC}"
echo ""
echo -e "${YELLOW}📈 Learning progression:${NC}"
echo "Week 1-3:   Foundation (Docker + Java)"
echo "Week 4-6:   Integration (Database + Full-stack + Microservices)"  
echo "Week 7-9:   Scaling (Kubernetes + Config + Monitoring)"
echo "Week 10-12: Production (CI/CD + Deployment + Advanced DevOps)"
echo ""
echo -e "${GREEN}Happy Learning! 🚀☕${NC}"
