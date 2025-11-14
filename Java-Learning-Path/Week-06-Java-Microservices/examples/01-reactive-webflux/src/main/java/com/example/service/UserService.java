package com.example.service;

import com.example.model.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ReactiveRedisTemplate<String, Object> redisTemplate;
    
    private static final String CACHE_PREFIX = "user:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    
    // Create user with validation
    public Mono<User> createUser(User user) {
        return validateEmailUnique(user.email())
            .then(userRepository.save(User.create(
                user.name(),
                user.email(),
                user.age(),
                user.department()
            )))
            .doOnNext(savedUser -> cacheUser(savedUser).subscribe())
            .doOnNext(savedUser -> publishUserEvent("USER_CREATED", savedUser));
    }
    
    // Find user by ID with caching
    public Mono<User> findById(Long id) {
        String cacheKey = CACHE_PREFIX + id;
        
        return redisTemplate.opsForValue()
            .get(cacheKey)
            .cast(User.class)
            .switchIfEmpty(
                userRepository.findById(id)
                    .doOnNext(user -> cacheUser(user).subscribe())
            )
            .doOnNext(user -> System.out.println("📋 Retrieved user: " + user.name()));
    }
    
    // Find all active users
    public Flux<User> findAllActiveUsers() {
        return userRepository.findByActiveTrue()
            .doOnNext(user -> System.out.println("🟢 Active user: " + user.name()))
            .delayElements(Duration.ofMillis(100)); // Simulate processing delay
    }
    
    // Search users by name
    public Flux<User> searchUsersByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name)
            .filter(user -> user.active())
            .take(20) // Limit results
            .doOnNext(user -> System.out.println("🔍 Found user: " + user.name()));
    }
    
    // Find users by department with stats
    public Mono<DepartmentStats> getUsersByDepartment(String department) {
        Mono<Long> totalCount = userRepository.countByDepartment(department);
        Flux<User> users = userRepository.findByDepartmentAndActive(department, true);
        
        return Mono.zip(
            totalCount,
            users.collectList(),
            users.map(User::age).filter(age -> age != null).reduce(Integer::sum),
            (total, userList, ageSum) -> new DepartmentStats(
                department,
                total,
                (long) userList.size(),
                userList,
                ageSum.map(sum -> sum.doubleValue() / userList.size()).orElse(0.0)
            )
        );
    }
    
    // Update user
    public Mono<User> updateUser(Long id, User updatedUser) {
        return userRepository.findById(id)
            .switchIfEmpty(Mono.error(new RuntimeException("User not found: " + id)))
            .flatMap(existingUser -> {
                User toUpdate = new User(
                    id,
                    updatedUser.name() != null ? updatedUser.name() : existingUser.name(),
                    updatedUser.email() != null ? updatedUser.email() : existingUser.email(),
                    updatedUser.age() != null ? updatedUser.age() : existingUser.age(),
                    updatedUser.department() != null ? updatedUser.department() : existingUser.department(),
                    existingUser.active(),
                    existingUser.createdAt(),
                    existingUser.updatedAt()
                ).withUpdatedTimestamp();
                
                return userRepository.save(toUpdate);
            })
            .doOnNext(user -> invalidateCache(id))
            .doOnNext(user -> publishUserEvent("USER_UPDATED", user));
    }
    
    // Deactivate user (soft delete)
    public Mono<Void> deactivateUser(Long id) {
        return userRepository.findById(id)
            .switchIfEmpty(Mono.error(new RuntimeException("User not found: " + id)))
            .flatMap(user -> userRepository.deactivateUser(id))
            .doOnNext(result -> invalidateCache(id))
            .doOnNext(result -> publishUserEvent("USER_DEACTIVATED", null))
            .then();
    }
    
    // Get user statistics
    public Mono<UserStats> getUserStatistics() {
        return Mono.zip(
            userRepository.count(),
            userRepository.findByActiveTrue().count(),
            userRepository.findRecentUsers().count(),
            (total, active, recent) -> new UserStats(total, active, recent)
        );
    }
    
    // Batch operations
    public Flux<User> createUsersInBatch(Flux<User> users) {
        return users
            .flatMap(this::createUser)
            .buffer(10) // Process in batches of 10
            .flatMap(Flux::fromIterable)
            .doOnNext(user -> System.out.println("📦 Batch processed user: " + user.name()));
    }
    
    // Stream users with filtering
    public Flux<User> streamUsers(Optional<String> department, Optional<Integer> minAge) {
        Flux<User> stream = userRepository.findByActiveTrue();
        
        if (department.isPresent()) {
            stream = stream.filter(user -> department.get().equals(user.department()));
        }
        
        if (minAge.isPresent()) {
            stream = stream.filter(user -> user.age() != null && user.age() >= minAge.get());
        }
        
        return stream
            .delayElements(Duration.ofMillis(500)) // Streaming delay
            .doOnNext(user -> System.out.println("📡 Streaming user: " + user.name()));
    }
    
    // Private helper methods
    private Mono<Void> validateEmailUnique(String email) {
        return userRepository.findByEmail(email)
            .flatMap(existingUser -> Mono.<Void>error(
                new RuntimeException("Email already exists: " + email)
            ))
            .then();
    }
    
    private Mono<Boolean> cacheUser(User user) {
        String cacheKey = CACHE_PREFIX + user.id();
        return redisTemplate.opsForValue()
            .set(cacheKey, user, CACHE_TTL);
    }
    
    private void invalidateCache(Long id) {
        String cacheKey = CACHE_PREFIX + id;
        redisTemplate.delete(cacheKey).subscribe();
    }
    
    private void publishUserEvent(String eventType, User user) {
        // Simulate event publishing
        System.out.println("📢 Event published: " + eventType + 
            (user != null ? " for user: " + user.name() : ""));
    }
    
    // DTOs
    public record DepartmentStats(
        String department,
        Long totalUsers,
        Long activeUsers,
        java.util.List<User> users,
        Double averageAge
    ) {}
    
    public record UserStats(
        Long totalUsers,
        Long activeUsers,
        Long recentUsers
    ) {}
}
