package com.example.observability;

import io.micrometer.core.instrument.*;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CustomMetricsService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomMetricsService.class);
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    // Custom counters
    private Counter orderCreatedCounter;
    private Counter orderFailedCounter;
    private Counter apiRequestCounter;
    private Counter errorCounter;
    
    // Custom timers
    private Timer orderProcessingTimer;
    private Timer databaseQueryTimer;
    private Timer externalApiTimer;
    private Timer cacheAccessTimer;
    
    // Custom gauges
    private AtomicInteger activeConnectionsGauge;
    private AtomicLong memoryUsageGauge;
    private AtomicInteger queueSizeGauge;
    private final Map<String, AtomicInteger> serviceHealthGauges = new ConcurrentHashMap<>();
    
    // Custom distribution summaries
    private DistributionSummary orderValueSummary;
    private DistributionSummary responseSizeSummary;
    
    @PostConstruct
    public void initializeMetrics() {
        logger.info("📊 Initializing custom metrics...");
        
        // Initialize counters
        orderCreatedCounter = Counter.builder("orders.created.total")
            .description("Total number of orders created")
            .tag("service", "order-service")
            .register(meterRegistry);
        
        orderFailedCounter = Counter.builder("orders.failed.total")
            .description("Total number of failed orders")
            .tag("service", "order-service")
            .register(meterRegistry);
        
        apiRequestCounter = Counter.builder("api.requests.total")
            .description("Total number of API requests")
            .register(meterRegistry);
        
        errorCounter = Counter.builder("application.errors.total")
            .description("Total number of application errors")
            .register(meterRegistry);
        
        // Initialize timers
        orderProcessingTimer = Timer.builder("order.processing.duration")
            .description("Order processing duration")
            .tag("operation", "process")
            .register(meterRegistry);
        
        databaseQueryTimer = Timer.builder("database.query.duration")
            .description("Database query execution time")
            .register(meterRegistry);
        
        externalApiTimer = Timer.builder("external.api.duration")
            .description("External API call duration")
            .register(meterRegistry);
        
        cacheAccessTimer = Timer.builder("cache.access.duration")
            .description("Cache access duration")
            .register(meterRegistry);
        
        // Initialize gauges
        activeConnectionsGauge = new AtomicInteger(0);
        Gauge.builder("connections.active")
            .description("Number of active connections")
            .register(meterRegistry, activeConnectionsGauge, AtomicInteger::get);
        
        memoryUsageGauge = new AtomicLong(0);
        Gauge.builder("memory.usage.bytes")
            .description("Current memory usage in bytes")
            .register(meterRegistry, memoryUsageGauge, AtomicLong::get);
        
        queueSizeGauge = new AtomicInteger(0);
        Gauge.builder("queue.size")
            .description("Current queue size")
            .register(meterRegistry, queueSizeGauge, AtomicInteger::get);
        
        // Initialize distribution summaries
        orderValueSummary = DistributionSummary.builder("order.value.distribution")
            .description("Distribution of order values")
            .baseUnit("USD")
            .register(meterRegistry);
        
        responseSizeSummary = DistributionSummary.builder("response.size.distribution")
            .description("Distribution of response sizes")
            .baseUnit("bytes")
            .register(meterRegistry);
        
        logger.info("✅ Custom metrics initialized successfully");
    }
    
    // Counter methods
    public void incrementOrderCreated(String orderType, String customerSegment) {
        Counter.builder("orders.created.total")
            .tag("type", orderType)
            .tag("customer.segment", customerSegment)
            .register(meterRegistry)
            .increment();
        
        orderCreatedCounter.increment();
        logger.debug("📈 Order created counter incremented: type={}, segment={}", orderType, customerSegment);
    }
    
    public void incrementOrderFailed(String reason, String orderType) {
        Counter.builder("orders.failed.total")
            .tag("reason", reason)
            .tag("type", orderType)
            .register(meterRegistry)
            .increment();
        
        orderFailedCounter.increment();
        logger.debug("📈 Order failed counter incremented: reason={}, type={}", reason, orderType);
    }
    
    public void incrementApiRequest(String endpoint, String method, int statusCode) {
        Counter.builder("api.requests.total")
            .tag("endpoint", endpoint)
            .tag("method", method)
            .tag("status", String.valueOf(statusCode))
            .register(meterRegistry)
            .increment();
        
        apiRequestCounter.increment();
    }
    
    public void incrementError(String errorType, String component) {
        Counter.builder("application.errors.total")
            .tag("type", errorType)
            .tag("component", component)
            .register(meterRegistry)
            .increment();
        
        errorCounter.increment();
        logger.warn("🚨 Error counter incremented: type={}, component={}", errorType, component);
    }
    
    // Timer methods
    public Timer.Sample startOrderProcessingTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordOrderProcessingTime(Timer.Sample sample, String orderType, boolean success) {
        sample.stop(Timer.builder("order.processing.duration")
            .tag("type", orderType)
            .tag("success", String.valueOf(success))
            .register(meterRegistry));
    }
    
    public void recordDatabaseQueryTime(Duration duration, String queryType, String table) {
        Timer.builder("database.query.duration")
            .tag("query.type", queryType)
            .tag("table", table)
            .register(meterRegistry)
            .record(duration);
        
        databaseQueryTimer.record(duration);
    }
    
    public void recordExternalApiTime(Duration duration, String service, String endpoint, boolean success) {
        Timer.builder("external.api.duration")
            .tag("service", service)
            .tag("endpoint", endpoint)
            .tag("success", String.valueOf(success))
            .register(meterRegistry)
            .record(duration);
        
        externalApiTimer.record(duration);
    }
    
    public void recordCacheAccess(Duration duration, String operation, boolean hit) {
        Timer.builder("cache.access.duration")
            .tag("operation", operation)
            .tag("hit", String.valueOf(hit))
            .register(meterRegistry)
            .record(duration);
        
        cacheAccessTimer.record(duration);
    }
    
    // Gauge methods
    public void setActiveConnections(int count) {
        activeConnectionsGauge.set(count);
    }
    
    public void incrementActiveConnections() {
        activeConnectionsGauge.incrementAndGet();
    }
    
    public void decrementActiveConnections() {
        activeConnectionsGauge.decrementAndGet();
    }
    
    public void updateMemoryUsage(long bytes) {
        memoryUsageGauge.set(bytes);
    }
    
    public void updateQueueSize(int size) {
        queueSizeGauge.set(size);
    }
    
    public void setServiceHealth(String serviceName, boolean healthy) {
        serviceHealthGauges.computeIfAbsent(serviceName, name -> {
            AtomicInteger gauge = new AtomicInteger(healthy ? 1 : 0);
            Gauge.builder("service.health")
                .tag("service", name)
                .description("Service health status (1=healthy, 0=unhealthy)")
                .register(meterRegistry, gauge, AtomicInteger::get);
            return gauge;
        }).set(healthy ? 1 : 0);
    }
    
    // Distribution summary methods
    public void recordOrderValue(double value, String currency, String category) {
        DistributionSummary.builder("order.value.distribution")
            .tag("currency", currency)
            .tag("category", category)
            .register(meterRegistry)
            .record(value);
        
        orderValueSummary.record(value);
    }
    
    public void recordResponseSize(long sizeBytes, String endpoint) {
        DistributionSummary.builder("response.size.distribution")
            .tag("endpoint", endpoint)
            .register(meterRegistry)
            .record(sizeBytes);
        
        responseSizeSummary.record(sizeBytes);
    }
    
    // Business metrics
    public void recordUserAction(String action, String userType, Duration processingTime) {
        Timer.builder("user.action.duration")
            .tag("action", action)
            .tag("user.type", userType)
            .description("Time taken to process user actions")
            .register(meterRegistry)
            .record(processingTime);
        
        Counter.builder("user.actions.total")
            .tag("action", action)
            .tag("user.type", userType)
            .description("Total number of user actions")
            .register(meterRegistry)
            .increment();
    }
    
    public void recordRevenue(double amount, String source, String currency) {
        DistributionSummary.builder("revenue.distribution")
            .tag("source", source)
            .tag("currency", currency)
            .description("Revenue distribution by source")
            .baseUnit(currency)
            .register(meterRegistry)
            .record(amount);
    }
    
    public void recordConversionRate(double rate, String campaign, String channel) {
        Gauge.builder("conversion.rate")
            .tag("campaign", campaign)
            .tag("channel", channel)
            .description("Conversion rate percentage")
            .register(meterRegistry, () -> rate);
    }
    
    // System metrics
    public void recordJVMMetrics() {
        Runtime runtime = Runtime.getRuntime();
        
        // Memory metrics
        Gauge.builder("jvm.memory.used")
            .register(meterRegistry, runtime, r -> r.totalMemory() - r.freeMemory());
        
        Gauge.builder("jvm.memory.free")
            .register(meterRegistry, runtime, Runtime::freeMemory);
        
        Gauge.builder("jvm.memory.total")
            .register(meterRegistry, runtime, Runtime::totalMemory);
        
        Gauge.builder("jvm.memory.max")
            .register(meterRegistry, runtime, Runtime::maxMemory);
        
        // CPU metrics
        Gauge.builder("jvm.processors.available")
            .register(meterRegistry, runtime, Runtime::availableProcessors);
    }
    
    // Custom health metrics
    public void recordHealthCheck(String component, boolean healthy, Duration checkDuration) {
        Timer.builder("health.check.duration")
            .tag("component", component)
            .tag("healthy", String.valueOf(healthy))
            .description("Health check execution time")
            .register(meterRegistry)
            .record(checkDuration);
        
        Gauge.builder("health.status")
            .tag("component", component)
            .description("Health status (1=healthy, 0=unhealthy)")
            .register(meterRegistry, () -> healthy ? 1.0 : 0.0);
    }
    
    // Performance metrics
    public void recordThroughput(String operation, int itemsProcessed, Duration timeWindow) {
        double throughputPerSecond = itemsProcessed / timeWindow.toSeconds();
        
        Gauge.builder("throughput.items.per.second")
            .tag("operation", operation)
            .description("Items processed per second")
            .register(meterRegistry, () -> throughputPerSecond);
    }
    
    // Get current metric values (for monitoring dashboards)
    public Map<String, Object> getCurrentMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        metrics.put("orders.created.total", orderCreatedCounter.count());
        metrics.put("orders.failed.total", orderFailedCounter.count());
        metrics.put("api.requests.total", apiRequestCounter.count());
        metrics.put("application.errors.total", errorCounter.count());
        
        metrics.put("connections.active", activeConnectionsGauge.get());
        metrics.put("memory.usage.bytes", memoryUsageGauge.get());
        metrics.put("queue.size", queueSizeGauge.get());
        
        metrics.put("order.processing.avg.duration", orderProcessingTimer.mean(java.util.concurrent.TimeUnit.MILLISECONDS));
        metrics.put("database.query.avg.duration", databaseQueryTimer.mean(java.util.concurrent.TimeUnit.MILLISECONDS));
        
        return metrics;
    }
}
