#!/bin/bash

# Java Container Learning Environment Setup Script
# This script sets up a complete development environment for Java containerization

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
NC='\033[0m' # No Color

# Functions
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

check_command() {
    if command -v "$1" &> /dev/null; then
        print_success "$1 is installed"
        return 0
    else
        print_warning "$1 is not installed"
        return 1
    fi
}

# Main setup function
main() {
    print_header "Java Container Learning Environment Setup"
    echo ""
    
    # Check operating system
    OS="$(uname -s)"
    case "${OS}" in
        Linux*)     MACHINE=Linux;;
        Darwin*)    MACHINE=Mac;;
        CYGWIN*)    MACHINE=Cygwin;;
        MINGW*)     MACHINE=MinGw;;
        MSYS*)      MACHINE=Git_Bash;;
        *)          MACHINE="UNKNOWN:${OS}"
    esac
    
    print_step "Detected operating system: $MACHINE"
    echo ""
    
    # Check prerequisites
    print_header "Checking Prerequisites"
    
    # Check Java
    if check_command "java"; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
        echo "  Version: $JAVA_VERSION"
        if [[ $JAVA_VERSION == 17* ]] || [[ $JAVA_VERSION == 1.17* ]]; then
            print_success "Java 17 detected"
        else
            print_warning "Java 17 recommended, found: $JAVA_VERSION"
        fi
    else
        print_error "Java is required. Please install Java 17+"
        echo "  Download from: https://adoptium.net/"
    fi
    
    # Check Maven
    if check_command "mvn"; then
        MVN_VERSION=$(mvn -version 2>&1 | head -n 1 | awk '{print $3}')
        echo "  Version: $MVN_VERSION"
    else
        print_warning "Maven not found. Installing via package manager recommended"
        echo "  Download from: https://maven.apache.org/download.cgi"
    fi
    
    # Check Gradle
    if check_command "gradle"; then
        GRADLE_VERSION=$(gradle -version 2>&1 | grep "Gradle" | awk '{print $2}')
        echo "  Version: $GRADLE_VERSION"
    else
        print_warning "Gradle not found. Installing via package manager recommended"
        echo "  Download from: https://gradle.org/install/"
    fi
    
    # Check Docker
    if check_command "docker"; then
        DOCKER_VERSION=$(docker --version | awk '{print $3}' | sed 's/,//')
        echo "  Version: $DOCKER_VERSION"
        
        # Check if Docker is running
        if docker info &> /dev/null; then
            print_success "Docker daemon is running"
        else
            print_error "Docker daemon is not running. Please start Docker Desktop"
        fi
    else
        print_error "Docker is required. Please install Docker Desktop"
        echo "  Download from: https://www.docker.com/products/docker-desktop"
    fi
    
    # Check Docker Compose
    if check_command "docker-compose" || docker compose version &> /dev/null; then
        if command -v docker-compose &> /dev/null; then
            COMPOSE_VERSION=$(docker-compose --version | awk '{print $3}' | sed 's/,//')
        else
            COMPOSE_VERSION=$(docker compose version --short)
        fi
        echo "  Version: $COMPOSE_VERSION"
        print_success "Docker Compose is available"
    else
        print_warning "Docker Compose not found"
    fi
    
    # Check kubectl
    if check_command "kubectl"; then
        KUBECTL_VERSION=$(kubectl version --client -o yaml | grep "gitVersion" | awk '{print $2}')
        echo "  Version: $KUBECTL_VERSION"
    else
        print_warning "kubectl not found (optional for later weeks)"
    fi
    
    echo ""
    
    # Create directory structure
    print_header "Setting up Project Structure"
    
    mkdir -p {Week-01-Java-Docker-Basics,Week-02-Spring-Boot-Containers,Week-03-Multi-Stage-Java-Builds,Week-04-Java-Database-Integration,Week-05-Spring-Boot-Compose,Week-06-Java-Microservices,Week-07-Kubernetes-Java-Apps,Week-08-Spring-Config-Management,Week-09-Java-Monitoring-Observability,Week-10-CI-CD-Java-Pipeline,Week-11-Production-Java-Deployment,Week-12-Advanced-Java-DevOps}/{examples,scripts,configs}
    
    print_success "Created learning directory structure"
    
    # Create common scripts
    print_step "Creating common utility scripts..."
    
    # Create docker-cleanup script
    cat > docker-cleanup.sh << 'EOF'
#!/bin/bash
echo "🧹 Cleaning up Docker resources..."

# Stop all containers
docker stop $(docker ps -q) 2>/dev/null || true

# Remove all containers
docker rm $(docker ps -aq) 2>/dev/null || true

# Remove dangling images
docker image prune -f

# Remove unused volumes
docker volume prune -f

# Remove unused networks
docker network prune -f

echo "✅ Docker cleanup completed"
EOF
    chmod +x docker-cleanup.sh
    
    # Create Java version checker
    cat > check-java-version.sh << 'EOF'
#!/bin/bash
echo "☕ Java Environment Information"
echo "================================"
echo "Java Version: $(java -version 2>&1 | head -n 1)"
echo "Java Home: $JAVA_HOME"
echo "Maven Version: $(mvn -version 2>&1 | head -n 1 || echo 'Not installed')"
echo "Gradle Version: $(gradle -version 2>&1 | grep Gradle || echo 'Not installed')"
echo ""
echo "🏃 Runtime Information"
echo "Available Processors: $(java -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap -XshowSettings:vm -version 2>&1 | grep "processors" || echo 'Unknown')"
echo "Max Memory: $(java -XX:+PrintFlagsFinal -version 2>&1 | grep MaxHeapSize | awk '{print $4/1024/1024 " MB"}' || echo 'Unknown')"
EOF
    chmod +x check-java-version.sh
    
    # Create Docker environment tester
    cat > test-docker-setup.sh << 'EOF'
#!/bin/bash
echo "🐳 Testing Docker Setup..."

# Test basic Docker functionality
echo "Testing basic Docker commands..."
if docker run --rm hello-world > /dev/null 2>&1; then
    echo "✅ Docker run test passed"
else
    echo "❌ Docker run test failed"
    exit 1
fi

# Test Java container
echo "Testing Java container..."
if docker run --rm eclipse-temurin:17-jre-alpine java -version > /dev/null 2>&1; then
    echo "✅ Java container test passed"
else
    echo "❌ Java container test failed"
fi

# Test Docker Compose
echo "Testing Docker Compose..."
if command -v docker-compose &> /dev/null || docker compose version &> /dev/null; then
    echo "✅ Docker Compose is available"
else
    echo "❌ Docker Compose not found"
fi

echo "🎉 Docker setup test completed"
EOF
    chmod +x test-docker-setup.sh
    
    print_success "Created utility scripts"
    
    # Create .gitignore
    print_step "Creating .gitignore file..."
    cat > .gitignore << 'EOF'
# Java
*.class
*.jar
*.war
*.ear
*.nar
hs_err_pid*
replay_pid*

# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next
release.properties
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# Gradle
.gradle
build/
!gradle/wrapper/gradle-wrapper.jar
!**/src/main/**/build/
!**/src/test/**/build/
gradle-app.setting
!gradle-wrapper.jar

# IDE
.idea/
*.iml
*.ipr
*.iws
.vscode/
.settings/
.project
.classpath
.factorypath

# Docker
.dockerignore

# Logs
logs/
*.log

# OS
.DS_Store
Thumbs.db

# Environment
.env
.env.local
.env.development
.env.test
.env.production

# Temporary files
temp/
tmp/
*.tmp
*.temp
EOF
    
    print_success "Created .gitignore file"
    
    # Download base Docker images
    print_header "Downloading Base Docker Images"
    
    images=(
        "eclipse-temurin:17-jre-alpine"
        "eclipse-temurin:17-jdk-alpine"
        "maven:3.9.6-eclipse-temurin-17-alpine"
        "gradle:8.5-jdk17-alpine"
        "postgres:15-alpine"
        "redis:7-alpine"
    )
    
    for image in "${images[@]}"; do
        print_step "Pulling $image..."
        if docker pull "$image" > /dev/null 2>&1; then
            print_success "Downloaded $image"
        else
            print_warning "Failed to download $image"
        fi
    done
    
    # Create sample projects
    print_header "Creating Sample Projects"
    
    # Week 1 Hello World
    mkdir -p Week-01-Java-Docker-Basics/examples/hello-world
    cat > Week-01-Java-Docker-Basics/examples/hello-world/HelloWorld.java << 'EOF'
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("🚀 Hello from Java Container!");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Container ready for learning!");
    }
}
EOF
    
    cat > Week-01-Java-Docker-Basics/examples/hello-world/Dockerfile << 'EOF'
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY HelloWorld.class .
CMD ["java", "HelloWorld"]
EOF
    
    print_success "Created Week 1 Hello World example"
    
    # Create learning tracker
    print_step "Creating learning progress tracker..."
    cat > learning-progress.md << 'EOF'
# Java Container Learning Progress 📊

## Learning Path Progress
- [ ] **Week 1:** Java Docker Basics
- [ ] **Week 2:** Spring Boot Containers  
- [ ] **Week 3:** Multi-Stage Java Builds
- [ ] **Week 4:** Java Database Integration
- [ ] **Week 5:** Spring Boot Compose
- [ ] **Week 6:** Java Microservices
- [ ] **Week 7:** Kubernetes Java Apps
- [ ] **Week 8:** Spring Config Management
- [ ] **Week 9:** Java Monitoring & Observability
- [ ] **Week 10:** CI/CD Java Pipeline
- [ ] **Week 11:** Production Java Deployment
- [ ] **Week 12:** Advanced Java DevOps

## Completed Projects
- [ ] Hello World Java Container
- [ ] Spring Boot REST API
- [ ] Multi-stage optimized builds
- [ ] Database integrated application
- [ ] Full-stack with Docker Compose
- [ ] Microservices architecture
- [ ] Kubernetes deployment
- [ ] Production monitoring setup

## Skills Acquired
- [ ] Java containerization
- [ ] Spring Boot optimization
- [ ] Multi-stage builds
- [ ] Database integration
- [ ] Microservices patterns
- [ ] Kubernetes deployment
- [ ] CI/CD automation
- [ ] Production best practices

## Next Steps
1. Complete current week exercises
2. Review and optimize previous projects
3. Explore advanced topics
4. Build portfolio projects

---
*Update this file as you progress through the learning path*
EOF
    
    print_success "Created learning progress tracker"
    
    # Final summary
    print_header "Setup Complete!"
    
    echo ""
    echo -e "${GREEN}🎉 Java Container Learning Environment Ready!${NC}"
    echo ""
    echo -e "${YELLOW}📋 What's been set up:${NC}"
    echo "  ✅ Directory structure for 12-week learning path"
    echo "  ✅ Common utility scripts"
    echo "  ✅ Base Docker images downloaded"
    echo "  ✅ Sample Hello World project"
    echo "  ✅ Learning progress tracker"
    echo ""
    echo -e "${YELLOW}🚀 Getting Started:${NC}"
    echo "  1. Check your setup: ./check-java-version.sh"
    echo "  2. Test Docker: ./test-docker-setup.sh"
    echo "  3. Start with Week 1: cd Week-01-Java-Docker-Basics"
    echo "  4. Build Hello World: cd examples/hello-world && javac HelloWorld.java && docker build -t hello-world ."
    echo ""
    echo -e "${YELLOW}📚 Useful Commands:${NC}"
    echo "  🧹 Clean Docker: ./docker-cleanup.sh"
    echo "  📊 Track Progress: Edit learning-progress.md"
    echo "  🔍 Check Environment: ./check-java-version.sh"
    echo ""
    echo -e "${BLUE}Happy Learning! 🚀☕${NC}"
}

# Run main function
main "$@"
