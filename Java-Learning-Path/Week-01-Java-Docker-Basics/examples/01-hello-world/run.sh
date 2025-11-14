#!/bin/bash

# Hello World Java Container Example
echo "🚀 Building and running Java Hello World container..."

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}➤ Compiling Java code...${NC}"
javac HelloWorld.java

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Java compilation successful${NC}"
else
    echo "❌ Java compilation failed"
    exit 1
fi

echo -e "${BLUE}➤ Building Docker image...${NC}"
docker build -t java-hello-world .

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Docker image built successfully${NC}"
else
    echo "❌ Docker build failed"
    exit 1
fi

echo -e "${BLUE}➤ Running container...${NC}"
docker run --rm java-hello-world

echo ""
echo -e "${YELLOW}🎉 Example completed successfully!${NC}"
echo ""
echo -e "${YELLOW}Try these commands:${NC}"
echo "docker run --rm java-hello-world java HelloWorld --keep-alive"
echo "docker run -it --rm java-hello-world sh"
