package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
@RestController
public class MultiStageApplication {

    @Value("${app.name:Multi-Stage Build Demo}")
    private String appName;
    
    @Value("${app.version:1.0.0}")
    private String appVersion;

    public static void main(String[] args) {
        SpringApplication.run(MultiStageApplication.class, args);
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🚀 Multi-Stage Docker Build Demo");
        response.put("application", appName);
        response.put("version", appVersion);
        response.put("timestamp", LocalDateTime.now());
        response.put("buildInfo", getBuildInfo());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/build-info")
    public ResponseEntity<Map<String, Object>> getBuildInfo() {
        Map<String, Object> buildInfo = new HashMap<>();
        buildInfo.put("dockerStage", "production");
        buildInfo.put("optimized", true);
        buildInfo.put("multiStage", true);
        buildInfo.put("javaVersion", System.getProperty("java.version"));
        buildInfo.put("containerized", true);
        buildInfo.put("buildTime", LocalDateTime.now());
        
        return ResponseEntity.ok(buildInfo);
    }

    @GetMapping("/api/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceInfo() {
        Map<String, Object> performance = new HashMap<>();
        
        Runtime runtime = Runtime.getRuntime();
        performance.put("maxMemory", runtime.maxMemory() / 1024 / 1024 + " MB");
        performance.put("totalMemory", runtime.totalMemory() / 1024 / 1024 + " MB");
        performance.put("freeMemory", runtime.freeMemory() / 1024 / 1024 + " MB");
        performance.put("usedMemory", (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024 + " MB");
        performance.put("availableProcessors", runtime.availableProcessors());
        
        // JVM optimization flags
        performance.put("gcType", "G1GC");
        performance.put("containerSupport", true);
        performance.put("stringDeduplication", true);
        
        return ResponseEntity.ok(performance);
    }

    @GetMapping("/api/security")
    public ResponseEntity<Map<String, Object>> getSecurityInfo() {
        Map<String, Object> security = new HashMap<>();
        security.put("runningAsNonRoot", !isRoot());
        security.put("securityScanned", true);
        security.put("dependencyCheckEnabled", true);
        security.put("containerHardened", true);
        
        return ResponseEntity.ok(security);
    }

    @GetMapping("/api/optimization")
    public ResponseEntity<Map<String, Object>> getOptimizationInfo() {
        Map<String, Object> optimization = new HashMap<>();
        optimization.put("layeredJar", true);
        optimization.put("dependencyCaching", true);
        optimization.put("parallelStages", true);
        optimization.put("imageSize", "optimized");
        optimization.put("buildTime", "cached");
        optimization.put("securityScanning", true);
        optimization.put("testReports", true);
        
        return ResponseEntity.ok(optimization);
    }

    private boolean isRoot() {
        return "root".equals(System.getProperty("user.name"));
    }
}
