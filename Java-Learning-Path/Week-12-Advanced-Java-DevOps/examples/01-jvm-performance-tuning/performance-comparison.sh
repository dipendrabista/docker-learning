#!/bin/bash

# JVM Performance Comparison Script
echo "🔧 JVM Performance Comparison Tool"
echo "=================================="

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

# Check if Java is installed
if ! command -v java &> /dev/null; then
    print_error "Java is not installed or not in PATH"
    exit 1
fi

# Check Java version
java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
major_version=$(echo $java_version | cut -d'.' -f1)

if [[ $major_version -lt 17 ]]; then
    print_warning "Java 17+ recommended for optimal performance features"
fi

print_success "Java version: $java_version"

# Compile Java files
print_step "Compiling JVM performance demo..."
if javac JVMTuningDemo.java; then
    print_success "Compilation successful"
else
    print_error "Compilation failed"
    exit 1
fi

# Performance test configurations
declare -A gc_configs=(
    ["Serial GC"]="-XX:+UseSerialGC"
    ["Parallel GC"]="-XX:+UseParallelGC -XX:ParallelGCThreads=4"
    ["G1GC"]="-XX:+UseG1GC -XX:G1HeapRegionSize=16m"
    ["ZGC"]="-XX:+UnlockExperimentalVMOptions -XX:+UseZGC"
)

# Memory configurations
declare -A memory_configs=(
    ["Small Heap"]="256m"
    ["Medium Heap"]="512m"
    ["Large Heap"]="1g"
)

# Create results directory
mkdir -p performance-results
timestamp=$(date +"%Y%m%d_%H%M%S")
results_file="performance-results/jvm_comparison_$timestamp.txt"

echo "🚀 JVM Performance Comparison Report" > $results_file
echo "Generated: $(date)" >> $results_file
echo "Java Version: $java_version" >> $results_file
echo "=======================================" >> $results_file
echo "" >> $results_file

print_step "Running performance benchmarks..."

# Test different GC algorithms
echo "📊 Garbage Collector Performance:" >> $results_file
echo "--------------------------------" >> $results_file

for gc_name in "${!gc_configs[@]}"; do
    gc_flags="${gc_configs[$gc_name]}"
    
    print_step "Testing $gc_name..."
    
    # Skip ZGC if Java version is too old
    if [[ "$gc_name" == "ZGC" && $major_version -lt 17 ]]; then
        print_warning "Skipping ZGC (requires Java 17+)"
        echo "$gc_name: Skipped (requires Java 17+)" >> $results_file
        continue
    fi
    
    # Run the test with current GC
    start_time=$(date +%s%N)
    
    if java $gc_flags -Xmx512m -XX:+PrintGC -XX:+PrintGCTimeStamps \
        JVMTuningDemo > /tmp/jvm_output_$timestamp.log 2>&1; then
        
        end_time=$(date +%s%N)
        execution_time=$(( (end_time - start_time) / 1000000 )) # Convert to milliseconds
        
        # Extract GC statistics
        gc_count=$(grep -c "GC" /tmp/jvm_output_$timestamp.log || echo "0")
        
        echo "$gc_name: ${execution_time}ms (GC Count: $gc_count)" >> $results_file
        print_success "$gc_name completed in ${execution_time}ms"
        
    else
        echo "$gc_name: Failed" >> $results_file
        print_error "$gc_name failed"
    fi
done

echo "" >> $results_file

# Test different heap sizes
echo "💾 Heap Size Performance:" >> $results_file
echo "------------------------" >> $results_file

for heap_name in "${!memory_configs[@]}"; do
    heap_size="${memory_configs[$heap_name]}"
    
    print_step "Testing $heap_name ($heap_size)..."
    
    start_time=$(date +%s%N)
    
    if java -Xmx$heap_size -XX:+UseG1GC JVMTuningDemo > /tmp/jvm_heap_$timestamp.log 2>&1; then
        end_time=$(date +%s%N)
        execution_time=$(( (end_time - start_time) / 1000000 ))
        
        echo "$heap_name ($heap_size): ${execution_time}ms" >> $results_file
        print_success "$heap_name completed in ${execution_time}ms"
    else
        echo "$heap_name ($heap_size): Failed" >> $results_file
        print_error "$heap_name failed"
    fi
done

echo "" >> $results_file

# JIT Compiler comparison
echo "⚡ JIT Compiler Performance:" >> $results_file
echo "---------------------------" >> $results_file

# Test different JIT configurations
declare -A jit_configs=(
    ["Client JIT"]="-client"
    ["Server JIT"]="-server"
    ["Tiered Compilation"]="-XX:+TieredCompilation"
    ["JVMCI Compiler"]="-XX:+UnlockExperimentalVMOptions -XX:+UseJVMCICompiler"
)

for jit_name in "${!jit_configs[@]}"; do
    jit_flags="${jit_configs[$jit_name]}"
    
    print_step "Testing $jit_name..."
    
    # Skip JVMCI if not available
    if [[ "$jit_name" == "JVMCI Compiler" && $major_version -lt 17 ]]; then
        print_warning "Skipping JVMCI (requires Java 17+)"
        echo "$jit_name: Skipped (requires Java 17+)" >> $results_file
        continue
    fi
    
    start_time=$(date +%s%N)
    
    if java $jit_flags -Xmx512m JVMTuningDemo > /tmp/jvm_jit_$timestamp.log 2>&1; then
        end_time=$(date +%s%N)
        execution_time=$(( (end_time - start_time) / 1000000 ))
        
        echo "$jit_name: ${execution_time}ms" >> $results_file
        print_success "$jit_name completed in ${execution_time}ms"
    else
        echo "$jit_name: Failed" >> $results_file
        print_error "$jit_name failed"
    fi
done

echo "" >> $results_file

# Container-aware settings test
if [[ -f /.dockerenv ]]; then
    echo "🐳 Container-Aware Settings:" >> $results_file
    echo "---------------------------" >> $results_file
    
    print_step "Testing container-aware settings..."
    
    # Test with container support
    start_time=$(date +%s%N)
    
    if java -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 \
        -XX:+UseG1GC JVMTuningDemo > /tmp/jvm_container_$timestamp.log 2>&1; then
        
        end_time=$(date +%s%N)
        execution_time=$(( (end_time - start_time) / 1000000 ))
        
        echo "Container Support: ${execution_time}ms" >> $results_file
        print_success "Container-aware settings completed in ${execution_time}ms"
    else
        echo "Container Support: Failed" >> $results_file
        print_error "Container-aware settings failed"
    fi
    
    echo "" >> $results_file
fi

# Generate performance summary
echo "📈 Performance Summary:" >> $results_file
echo "=====================" >> $results_file

print_step "Generating performance summary..."

# Find best performing configuration
best_gc=$(grep -E "(Serial GC|Parallel GC|G1GC|ZGC):" $results_file | sort -k2 -n | head -1)
best_heap=$(grep -E "(Small Heap|Medium Heap|Large Heap):" $results_file | sort -k3 -n | head -1)
best_jit=$(grep -E "(Client JIT|Server JIT|Tiered Compilation|JVMCI Compiler):" $results_file | sort -k3 -n | head -1)

echo "Best GC Performance: $best_gc" >> $results_file
echo "Best Heap Size: $best_heap" >> $results_file
echo "Best JIT Compiler: $best_jit" >> $results_file

echo "" >> $results_file
echo "Recommendations:" >> $results_file
echo "- For low-latency applications: Use ZGC or G1GC" >> $results_file
echo "- For high-throughput applications: Use Parallel GC" >> $results_file
echo "- For containerized applications: Use container-aware settings" >> $results_file
echo "- Monitor with JFR and application-specific metrics" >> $results_file

# Display results
print_success "Performance comparison completed!"
echo ""
echo -e "${YELLOW}📊 Results saved to: $results_file${NC}"
echo ""
echo -e "${YELLOW}📋 Quick Summary:${NC}"
cat $results_file | grep -E "(Best|Recommendations)" | tail -6

# Build Docker images for comparison
print_step "Building Docker images for containerized performance testing..."

if docker build -f Dockerfile.g1gc -t jvm-performance-g1gc .; then
    print_success "G1GC Docker image built"
else
    print_warning "Failed to build G1GC Docker image"
fi

if [[ $major_version -ge 17 ]]; then
    if docker build -f Dockerfile.zgc -t jvm-performance-zgc .; then
        print_success "ZGC Docker image built"
    else
        print_warning "Failed to build ZGC Docker image"
    fi
fi

echo ""
echo -e "${YELLOW}🔧 Additional Commands:${NC}"
echo "docker run --rm jvm-performance-g1gc     # Test G1GC in container"
if [[ $major_version -ge 17 ]]; then
    echo "docker run --rm jvm-performance-zgc      # Test ZGC in container"
fi
echo "java -XX:+PrintFlagsFinal -version       # View all JVM flags"
echo "java -XX:+PrintCommandLineFlags -version # View active JVM flags"

# Cleanup temporary files
rm -f /tmp/jvm_*_$timestamp.log
