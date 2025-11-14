package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.time.Duration;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    // Create user
    @PostMapping
    public Mono<ResponseEntity<User>> createUser(@Valid @RequestBody User user) {
        return userService.createUser(user)
            .map(savedUser -> ResponseEntity.status(HttpStatus.CREATED).body(savedUser))
            .onErrorResume(throwable -> 
                Mono.just(ResponseEntity.badRequest().build())
            );
    }
    
    // Get user by ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<User>> getUserById(@PathVariable Long id) {
        return userService.findById(id)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    // Get all active users
    @GetMapping
    public Flux<User> getAllActiveUsers() {
        return userService.findAllActiveUsers();
    }
    
    // Search users by name
    @GetMapping("/search")
    public Flux<User> searchUsers(@RequestParam String name) {
        return userService.searchUsersByName(name);
    }
    
    // Get users by department with statistics
    @GetMapping("/department/{department}")
    public Mono<UserService.DepartmentStats> getUsersByDepartment(@PathVariable String department) {
        return userService.getUsersByDepartment(department);
    }
    
    // Update user
    @PutMapping("/{id}")
    public Mono<ResponseEntity<User>> updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user)
            .map(ResponseEntity::ok)
            .onErrorResume(throwable -> 
                Mono.just(ResponseEntity.notFound().build())
            );
    }
    
    // Deactivate user (soft delete)
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deactivateUser(@PathVariable Long id) {
        return userService.deactivateUser(id)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .onErrorResume(throwable -> 
                Mono.just(ResponseEntity.notFound().build())
            );
    }
    
    // Get user statistics
    @GetMapping("/stats")
    public Mono<UserService.UserStats> getUserStatistics() {
        return userService.getUserStatistics();
    }
    
    // Server-Sent Events - Stream users
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> streamUsers(
            @RequestParam Optional<String> department,
            @RequestParam Optional<Integer> minAge) {
        
        return userService.streamUsers(department, minAge)
            .delayElements(Duration.ofSeconds(1)); // 1 second delay between events
    }
    
    // Bulk create users
    @PostMapping("/batch")
    public Flux<User> createUsersInBatch(@RequestBody Flux<User> users) {
        return userService.createUsersInBatch(users);
    }
    
    // Health check endpoint
    @GetMapping("/health")
    public Mono<ResponseEntity<HealthStatus>> healthCheck() {
        return userService.getUserStatistics()
            .map(stats -> new HealthStatus("UP", "User service is running", stats))
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new HealthStatus("DOWN", "User service is not available", null)));
    }
    
    // Error handling
    @ExceptionHandler(RuntimeException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleRuntimeException(RuntimeException ex) {
        return Mono.just(ResponseEntity.badRequest()
            .body(new ErrorResponse("BAD_REQUEST", ex.getMessage())));
    }
    
    // DTOs
    public record HealthStatus(
        String status,
        String message,
        UserService.UserStats stats
    ) {}
    
    public record ErrorResponse(
        String code,
        String message
    ) {}
}
