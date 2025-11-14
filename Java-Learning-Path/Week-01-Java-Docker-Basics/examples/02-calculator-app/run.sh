#!/bin/bash

# Interactive Java Calculator Example
echo "🧮 Building and running Java Calculator container..."

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${BLUE}➤ Compiling Java code...${NC}"
javac Calculator.java

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Java compilation successful${NC}"
else
    echo -e "${RED}❌ Java compilation failed${NC}"
    exit 1
fi

echo -e "${BLUE}➤ Building Docker image...${NC}"
docker build -t java-calculator .

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Docker image built successfully${NC}"
else
    echo -e "${RED}❌ Docker build failed${NC}"
    exit 1
fi

echo -e "${BLUE}➤ Starting interactive calculator...${NC}"
echo ""
echo -e "${YELLOW}🎯 Calculator Instructions:${NC}"
echo "- Enter numbers and operators when prompted"
echo "- Supported operators: +, -, *, /, %, ^"
echo "- Type 'quit' or 'exit' to stop"
echo "- Press Ctrl+C to force exit"
echo ""
echo -e "${YELLOW}Starting calculator in 3 seconds...${NC}"
sleep 3

# Run calculator interactively
docker run -it --rm java-calculator

echo ""
echo -e "${GREEN}🎉 Calculator session completed!${NC}"
echo ""
echo -e "${YELLOW}💡 Tips:${NC}"
echo "- Run again: ./run.sh"
echo "- Non-interactive test: echo '10\n+\n5\nquit' | docker run -i --rm java-calculator"
echo "- Debug mode: docker run -it --rm java-calculator sh"
