// Java 21 Virtual Threads Demo
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

public class VirtualThreadsDemo {
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("🧵 Java 21 Virtual Threads Demo");
        System.out.println("===============================");
        
        // Performance comparison
        performanceComparison();
        
        // Virtual threads with structured concurrency
        structuredConcurrencyDemo();
        
        // Scoped values demo
        scopedValuesDemo();
        
        // Virtual threads in HTTP client
        httpClientDemo();
        
        System.out.println("✅ Virtual Threads demo completed!");
    }
    
    private static void performanceComparison() throws InterruptedException {
        System.out.println("\n⚡ Performance Comparison: Platform Threads vs Virtual Threads");
        
        int taskCount = 10_000;
        int sleepTimeMs = 100;
        
        // Platform threads
        System.out.println("Testing Platform Threads...");
        long platformTime = measureExecutionTime(() -> {
            try (ExecutorService executor = Executors.newFixedThreadPool(200)) {
                List<Future<String>> futures = IntStream.range(0, taskCount)
                    .mapToObj(i -> executor.submit(() -> {
                        try {
                            Thread.sleep(sleepTimeMs);
                            return "Platform task " + i + " completed";
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return "Platform task " + i + " interrupted";
                        }
                    }))
                    .toList();
                
                // Wait for all tasks to complete
                futures.forEach(future -> {
                    try {
                        future.get();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });
        
        // Virtual threads
        System.out.println("Testing Virtual Threads...");
        long virtualTime = measureExecutionTime(() -> {
            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<String>> futures = IntStream.range(0, taskCount)
                    .mapToObj(i -> executor.submit(() -> {
                        try {
                            Thread.sleep(sleepTimeMs);
                            return "Virtual task " + i + " completed";
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return "Virtual task " + i + " interrupted";
                        }
                    }))
                    .toList();
                
                // Wait for all tasks to complete
                futures.forEach(future -> {
                    try {
                        future.get();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        });
        
        System.out.printf("Platform Threads: %d ms%n", platformTime);
        System.out.printf("Virtual Threads:  %d ms%n", virtualTime);
        System.out.printf("Improvement: %.2fx faster%n", (double) platformTime / virtualTime);
    }
    
    private static void structuredConcurrencyDemo() {
        System.out.println("\n🏗️ Structured Concurrency Demo");
        
        // Simulated structured concurrency pattern
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("Starting structured concurrent tasks...");
            
            CompletableFuture<String> userService = CompletableFuture
                .supplyAsync(() -> fetchUserData(1), executor);
            
            CompletableFuture<String> orderService = CompletableFuture
                .supplyAsync(() -> fetchOrderData(1), executor);
            
            CompletableFuture<String> paymentService = CompletableFuture
                .supplyAsync(() -> fetchPaymentData(1), executor);
            
            // Wait for all services to complete
            CompletableFuture<Void> allServices = CompletableFuture.allOf(
                userService, orderService, paymentService
            );
            
            allServices.join();
            
            System.out.println("All services completed:");
            System.out.println("- " + userService.join());
            System.out.println("- " + orderService.join());
            System.out.println("- " + paymentService.join());
            
        } catch (Exception e) {
            System.err.println("Structured concurrency failed: " + e.getMessage());
        }
    }
    
    private static void scopedValuesDemo() {
        System.out.println("\n🔒 Scoped Values Demo (Concept)");
        
        // Note: This is a conceptual demo as ScopedValue is preview in Java 21
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            String requestId = "REQ-" + System.currentTimeMillis();
            
            System.out.println("Request ID: " + requestId);
            
            // Simulate request processing with context
            Future<String> future = executor.submit(() -> {
                return processRequest(requestId);
            });
            
            System.out.println("Result: " + future.get());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void httpClientDemo() {
        System.out.println("\n🌐 Virtual Threads with HTTP Client Demo");
        
        List<String> urls = List.of(
            "https://jsonplaceholder.typicode.com/posts/1",
            "https://jsonplaceholder.typicode.com/posts/2",
            "https://jsonplaceholder.typicode.com/posts/3",
            "https://jsonplaceholder.typicode.com/posts/4",
            "https://jsonplaceholder.typicode.com/posts/5"
        );
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            long startTime = System.currentTimeMillis();
            
            List<Future<String>> futures = urls.stream()
                .map(url -> executor.submit(() -> simulateHttpCall(url)))
                .toList();
            
            System.out.println("Making concurrent HTTP calls...");
            
            for (int i = 0; i < futures.size(); i++) {
                try {
                    String result = futures.get(i).get();
                    System.out.println("Response " + (i + 1) + ": " + result);
                } catch (Exception e) {
                    System.err.println("HTTP call failed: " + e.getMessage());
                }
            }
            
            long endTime = System.currentTimeMillis();
            System.out.println("All HTTP calls completed in " + (endTime - startTime) + "ms");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Utility methods
    private static long measureExecutionTime(Runnable task) {
        long startTime = System.currentTimeMillis();
        task.run();
        return System.currentTimeMillis() - startTime;
    }
    
    private static String fetchUserData(int userId) {
        simulateDelay(200); // Simulate database call
        return "User data for ID: " + userId;
    }
    
    private static String fetchOrderData(int userId) {
        simulateDelay(300); // Simulate service call
        return "Order data for user: " + userId;
    }
    
    private static String fetchPaymentData(int userId) {
        simulateDelay(150); // Simulate payment service call
        return "Payment data for user: " + userId;
    }
    
    private static String processRequest(String requestId) {
        simulateDelay(100);
        return "Processed request: " + requestId + " on thread: " + Thread.currentThread().getName();
    }
    
    private static String simulateHttpCall(String url) {
        simulateDelay(500 + (int)(Math.random() * 500)); // Simulate HTTP latency
        return "Response from " + url + " (simulated)";
    }
    
    private static void simulateDelay(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    // Demonstration of thread information
    static {
        System.out.println("🔍 Thread Information:");
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Current thread: " + Thread.currentThread().getName());
        System.out.println("Is virtual thread: " + Thread.currentThread().isVirtual());
    }
}
