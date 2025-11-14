package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@SpringBootApplication
@RestController
public class DemoApplication {

    @Value("${app.name:Spring Boot Docker Demo}")
    private String appName;
    
    @Value("${app.version:1.0.0}")
    private String appVersion;
    
    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🚀 Welcome to " + appName);
        response.put("version", appVersion);
        response.put("profile", activeProfile);
        response.put("timestamp", LocalDateTime.now());
        response.put("javaVersion", System.getProperty("java.version"));
        response.put("containerized", isRunningInContainer());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers() {
        List<Map<String, Object>> users = new ArrayList<>();
        
        Map<String, Object> user1 = new HashMap<>();
        user1.put("id", 1);
        user1.put("name", "John Doe");
        user1.put("email", "john@example.com");
        user1.put("role", "Developer");
        users.add(user1);
        
        Map<String, Object> user2 = new HashMap<>();
        user2.put("id", 2);
        user2.put("name", "Jane Smith");
        user2.put("email", "jane@example.com");
        user2.put("role", "Designer");
        users.add(user2);
        
        Map<String, Object> user3 = new HashMap<>();
        user3.put("id", 3);
        user3.put("name", "Bob Johnson");
        user3.put("email", "bob@example.com");
        user3.put("role", "Manager");
        users.add(user3);
        
        return ResponseEntity.ok(users);
    }

    @PostMapping("/api/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, String> user) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "✅ User created successfully");
        response.put("user", user);
        response.put("id", System.currentTimeMillis());
        response.put("createdAt", LocalDateTime.now());
        response.put("createdBy", "Spring Boot Container");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/api/system")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> system = new HashMap<>();
        
        Runtime runtime = Runtime.getRuntime();
        system.put("availableProcessors", runtime.availableProcessors());
        system.put("maxMemory", runtime.maxMemory() / 1024 / 1024 + " MB");
        system.put("totalMemory", runtime.totalMemory() / 1024 / 1024 + " MB");
        system.put("freeMemory", runtime.freeMemory() / 1024 / 1024 + " MB");
        system.put("osName", System.getProperty("os.name"));
        system.put("osArch", System.getProperty("os.arch"));
        system.put("javaVendor", System.getProperty("java.vendor"));
        system.put("containerized", isRunningInContainer());
        
        return ResponseEntity.ok(system);
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> customHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", appName);
        health.put("version", appVersion);
        health.put("timestamp", LocalDateTime.now());
        health.put("uptime", getUptime());
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/api/hello/{name}")
    public ResponseEntity<Map<String, Object>> sayHello(@PathVariable String name) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "👋 Hello " + name + "!");
        response.put("timestamp", LocalDateTime.now());
        response.put("from", "Spring Boot Container");
        response.put("profile", activeProfile);
        
        return ResponseEntity.ok(response);
    }

    private boolean isRunningInContainer() {
        return System.getenv("CONTAINER_ENV") != null || 
               System.getenv("HOSTNAME") != null && System.getenv("HOSTNAME").length() == 12;
    }

    private String getUptime() {
        long uptimeMs = System.currentTimeMillis() - getStartTime();
        long seconds = uptimeMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        
        return String.format("%d hours, %d minutes, %d seconds", 
                            hours, minutes % 60, seconds % 60);
    }

    private long getStartTime() {
        return java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime();
    }
}
