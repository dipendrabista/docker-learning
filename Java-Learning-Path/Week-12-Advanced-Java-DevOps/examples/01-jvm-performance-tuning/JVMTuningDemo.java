// JVM Performance Tuning and Optimization Demo
import java.lang.management.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

public class JVMTuningDemo {
    
    private static final int ITERATIONS = 1_000_000;
    private static final int THREAD_COUNT = Runtime.getRuntime().availableProcessors();
    
    public static void main(String[] args) throws Exception {
        System.out.println("🔧 JVM Performance Tuning Demo");
        System.out.println("===============================");
        
        printJVMInfo();
        printGCInfo();
        
        // Memory performance tests
        memoryAllocationBenchmark();
        
        // CPU performance tests
        cpuIntensiveBenchmark();
        
        // Garbage collection stress test
        gcStressTest();
        
        // Thread pool optimization
        threadPoolOptimization();
        
        // Memory leak detection
        memoryLeakDetection();
        
        // JIT compilation analysis
        jitCompilationAnalysis();
        
        System.out.println("✅ JVM Performance analysis completed!");
    }
    
    private static void printJVMInfo() {
        System.out.println("\n📊 JVM Information:");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Java Vendor: " + System.getProperty("java.vendor"));
        System.out.println("JVM Name: " + System.getProperty("java.vm.name"));
        System.out.println("JVM Version: " + System.getProperty("java.vm.version"));
        
        Runtime runtime = Runtime.getRuntime();
        System.out.printf("Available Processors: %d%n", runtime.availableProcessors());
        System.out.printf("Max Memory: %.2f MB%n", runtime.maxMemory() / 1024.0 / 1024.0);
        System.out.printf("Total Memory: %.2f MB%n", runtime.totalMemory() / 1024.0 / 1024.0);
        System.out.printf("Free Memory: %.2f MB%n", runtime.freeMemory() / 1024.0 / 1024.0);
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        System.out.printf("Heap Used: %.2f MB%n", heapUsage.getUsed() / 1024.0 / 1024.0);
        System.out.printf("Heap Committed: %.2f MB%n", heapUsage.getCommitted() / 1024.0 / 1024.0);
        System.out.printf("Non-Heap Used: %.2f MB%n", nonHeapUsage.getUsed() / 1024.0 / 1024.0);
    }
    
    private static void printGCInfo() {
        System.out.println("\n🗑️ Garbage Collection Information:");
        
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            System.out.printf("GC Name: %s%n", gcBean.getName());
            System.out.printf("Collection Count: %d%n", gcBean.getCollectionCount());
            System.out.printf("Collection Time: %d ms%n", gcBean.getCollectionTime());
            System.out.printf("Memory Pool Names: %s%n", Arrays.toString(gcBean.getMemoryPoolNames()));
            System.out.println();
        }
    }
    
    private static void memoryAllocationBenchmark() {
        System.out.println("\n💾 Memory Allocation Benchmark:");
        
        // Test 1: Array allocation
        long startTime = System.nanoTime();
        List<int[]> arrays = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            arrays.add(new int[1000]);
        }
        long endTime = System.nanoTime();
        System.out.printf("Array allocation: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
        
        // Test 2: Object allocation
        startTime = System.nanoTime();
        List<TestObject> objects = new ArrayList<>();
        for (int i = 0; i < 100000; i++) {
            objects.add(new TestObject("Test " + i, i));
        }
        endTime = System.nanoTime();
        System.out.printf("Object allocation: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
        
        // Test 3: String concatenation vs StringBuilder
        testStringPerformance();
        
        // Force GC and measure memory usage
        System.gc();
        MemoryUsage heapUsage = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        System.out.printf("Heap after allocation: %.2f MB%n", heapUsage.getUsed() / 1024.0 / 1024.0);
    }
    
    private static void testStringPerformance() {
        // String concatenation (inefficient)
        long startTime = System.nanoTime();
        String result = "";
        for (int i = 0; i < 5000; i++) {
            result += "Test " + i + " ";
        }
        long endTime = System.nanoTime();
        System.out.printf("String concatenation: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
        
        // StringBuilder (efficient)
        startTime = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append("Test ").append(i).append(" ");
        }
        String sbResult = sb.toString();
        endTime = System.nanoTime();
        System.out.printf("StringBuilder: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
    }
    
    private static void cpuIntensiveBenchmark() {
        System.out.println("\n🧮 CPU Intensive Benchmark:");
        
        // Single-threaded prime calculation
        long startTime = System.nanoTime();
        int primeCount = countPrimesSingleThreaded(100000);
        long endTime = System.nanoTime();
        System.out.printf("Single-threaded primes up to 100,000: %d (%.2f ms)%n", 
            primeCount, (endTime - startTime) / 1_000_000.0);
        
        // Multi-threaded prime calculation
        startTime = System.nanoTime();
        int multiThreadedPrimeCount = countPrimesMultiThreaded(100000);
        endTime = System.nanoTime();
        System.out.printf("Multi-threaded primes up to 100,000: %d (%.2f ms)%n", 
            multiThreadedPrimeCount, (endTime - startTime) / 1_000_000.0);
        
        // Stream parallel vs sequential
        streamParallelBenchmark();
    }
    
    private static int countPrimesSingleThreaded(int limit) {
        int count = 0;
        for (int i = 2; i <= limit; i++) {
            if (isPrime(i)) {
                count++;
            }
        }
        return count;
    }
    
    private static int countPrimesMultiThreaded(int limit) {
        return (int) IntStream.rangeClosed(2, limit)
            .parallel()
            .filter(JVMTuningDemo::isPrime)
            .count();
    }
    
    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
    
    private static void streamParallelBenchmark() {
        List<Integer> numbers = IntStream.rangeClosed(1, 1_000_000)
            .boxed()
            .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        
        // Sequential stream
        long startTime = System.nanoTime();
        long sequentialSum = numbers.stream()
            .mapToLong(i -> (long) i * i)
            .sum();
        long endTime = System.nanoTime();
        System.out.printf("Sequential stream: %.2f ms (sum: %d)%n", 
            (endTime - startTime) / 1_000_000.0, sequentialSum);
        
        // Parallel stream
        startTime = System.nanoTime();
        long parallelSum = numbers.parallelStream()
            .mapToLong(i -> (long) i * i)
            .sum();
        endTime = System.nanoTime();
        System.out.printf("Parallel stream: %.2f ms (sum: %d)%n", 
            (endTime - startTime) / 1_000_000.0, parallelSum);
    }
    
    private static void gcStressTest() {
        System.out.println("\n🗑️ Garbage Collection Stress Test:");
        
        long initialGcCount = getTotalGcCount();
        long initialGcTime = getTotalGcTime();
        
        // Create and discard many objects
        for (int round = 0; round < 5; round++) {
            List<Object> objects = new ArrayList<>();
            for (int i = 0; i < 100000; i++) {
                objects.add(new TestObject("GC Test " + i, i));
                if (i % 10000 == 0) {
                    // Occasionally clear some objects
                    objects.clear();
                    objects = new ArrayList<>();
                }
            }
            objects.clear(); // Make objects eligible for GC
        }
        
        // Force GC and measure
        System.gc();
        
        long finalGcCount = getTotalGcCount();
        long finalGcTime = getTotalGcTime();
        
        System.out.printf("GC Collections during test: %d%n", finalGcCount - initialGcCount);
        System.out.printf("GC Time during test: %d ms%n", finalGcTime - initialGcTime);
    }
    
    private static long getTotalGcCount() {
        return ManagementFactory.getGarbageCollectorMXBeans()
            .stream()
            .mapToLong(GarbageCollectorMXBean::getCollectionCount)
            .sum();
    }
    
    private static long getTotalGcTime() {
        return ManagementFactory.getGarbageCollectorMXBeans()
            .stream()
            .mapToLong(GarbageCollectorMXBean::getCollectionTime)
            .sum();
    }
    
    private static void threadPoolOptimization() {
        System.out.println("\n🧵 Thread Pool Optimization:");
        
        // Test different thread pool configurations
        testThreadPool("Fixed Thread Pool", Executors.newFixedThreadPool(THREAD_COUNT));
        testThreadPool("Cached Thread Pool", Executors.newCachedThreadPool());
        testThreadPool("Work Stealing Pool", ForkJoinPool.commonPool());
        
        // Custom thread pool with monitoring
        ThreadPoolExecutor customPool = new ThreadPoolExecutor(
            THREAD_COUNT, THREAD_COUNT * 2,
            60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            new ThreadFactory() {
                private int threadNumber = 1;
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "CustomPool-" + threadNumber++);
                    t.setDaemon(false);
                    return t;
                }
            }
        );
        
        testCustomThreadPool(customPool);
    }
    
    private static void testThreadPool(String poolName, ExecutorService executor) {
        long startTime = System.nanoTime();
        
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            final int taskId = i;
            futures.add(executor.submit(() -> {
                // Simulate some work
                int sum = 0;
                for (int j = 0; j < 1000; j++) {
                    sum += j * taskId;
                }
                return sum;
            }));
        }
        
        // Wait for all tasks to complete
        for (Future<Integer> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        long endTime = System.nanoTime();
        System.out.printf("%s: %.2f ms%n", poolName, (endTime - startTime) / 1_000_000.0);
        
        executor.shutdown();
    }
    
    private static void testCustomThreadPool(ThreadPoolExecutor executor) {
        long startTime = System.nanoTime();
        
        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> {
                try {
                    Thread.sleep(1); // Simulate work
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Monitor thread pool metrics
        while (executor.getActiveCount() > 0 || executor.getQueue().size() > 0) {
            System.out.printf("Active: %d, Queue: %d, Completed: %d%n",
                executor.getActiveCount(),
                executor.getQueue().size(),
                executor.getCompletedTaskCount());
            
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        long endTime = System.nanoTime();
        System.out.printf("Custom Thread Pool: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
        
        executor.shutdown();
    }
    
    private static void memoryLeakDetection() {
        System.out.println("\n🔍 Memory Leak Detection:");
        
        MemoryUsage beforeHeap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        System.out.printf("Heap before test: %.2f MB%n", beforeHeap.getUsed() / 1024.0 / 1024.0);
        
        // Simulate potential memory leak
        Map<String, Object> cache = new HashMap<>();
        for (int i = 0; i < 100000; i++) {
            cache.put("key" + i, new TestObject("Cached " + i, i));
        }
        
        MemoryUsage afterAllocation = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        System.out.printf("Heap after allocation: %.2f MB%n", afterAllocation.getUsed() / 1024.0 / 1024.0);
        
        // Clear cache (fixing the "leak")
        cache.clear();
        System.gc();
        
        MemoryUsage afterCleanup = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        System.out.printf("Heap after cleanup: %.2f MB%n", afterCleanup.getUsed() / 1024.0 / 1024.0);
        
        double memoryReclaimed = (afterAllocation.getUsed() - afterCleanup.getUsed()) / 1024.0 / 1024.0;
        System.out.printf("Memory reclaimed: %.2f MB%n", memoryReclaimed);
    }
    
    private static void jitCompilationAnalysis() {
        System.out.println("\n⚡ JIT Compilation Analysis:");
        
        CompilationMXBean compilationBean = ManagementFactory.getCompilationMXBean();
        if (compilationBean.isCompilationTimeMonitoringSupported()) {
            long initialCompilationTime = compilationBean.getTotalCompilationTime();
            
            // Run a method many times to trigger JIT compilation
            long result = 0;
            for (int i = 0; i < 1_000_000; i++) {
                result += fibonacciIterative(20);
            }
            
            long finalCompilationTime = compilationBean.getTotalCompilationTime();
            
            System.out.printf("JIT Compilation time during test: %d ms%n", 
                finalCompilationTime - initialCompilationTime);
            System.out.printf("Fibonacci result (to prevent optimization): %d%n", result);
        } else {
            System.out.println("JIT compilation time monitoring not supported");
        }
    }
    
    private static long fibonacciIterative(int n) {
        if (n <= 1) return n;
        
        long prev = 0, curr = 1;
        for (int i = 2; i <= n; i++) {
            long next = prev + curr;
            prev = curr;
            curr = next;
        }
        return curr;
    }
    
    // Test object for memory allocation tests
    static class TestObject {
        private final String name;
        private final int value;
        private final long timestamp;
        private final List<Integer> data;
        
        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
            this.timestamp = System.currentTimeMillis();
            this.data = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                data.add(i * value);
            }
        }
        
        @Override
        public String toString() {
            return "TestObject{name='" + name + "', value=" + value + "}";
        }
    }
}
