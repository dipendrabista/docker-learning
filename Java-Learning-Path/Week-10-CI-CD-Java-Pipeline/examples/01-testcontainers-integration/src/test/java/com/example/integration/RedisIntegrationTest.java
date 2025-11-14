package com.example.integration;

import com.example.model.User;
import com.example.service.UserCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
class RedisIntegrationTest {
    
    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379)
            .withCommand("redis-server", "--requirepass", "testpass");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
        registry.add("spring.data.redis.password", () -> "testpass");
        registry.add("spring.data.redis.timeout", () -> "2000ms");
    }
    
    @Autowired
    private UserCacheService userCacheService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        // Clear Redis cache before each test
        redisTemplate.getConnectionFactory().getConnection().flushAll();
    }
    
    @Test
    void shouldCacheAndRetrieveUser() {
        // Given
        User user = User.builder()
            .id(1L)
            .name("John Doe")
            .email("john.doe@example.com")
            .age(30)
            .department("Engineering")
            .build();
        
        // When
        userCacheService.cacheUser(user);
        Optional<User> cachedUser = userCacheService.getCachedUser(1L);
        
        // Then
        assertThat(cachedUser).isPresent();
        assertThat(cachedUser.get().getName()).isEqualTo("John Doe");
        assertThat(cachedUser.get().getEmail()).isEqualTo("john.doe@example.com");
        assertThat(cachedUser.get().getDepartment()).isEqualTo("Engineering");
    }
    
    @Test
    void shouldHandleCacheExpiration() {
        // Given
        User user = User.builder()
            .id(2L)
            .name("Jane Smith")
            .email("jane.smith@example.com")
            .age(28)
            .department("Marketing")
            .build();
        
        // When - Cache with short TTL
        userCacheService.cacheUser(user, Duration.ofSeconds(2));
        
        // Then - Should be present initially
        Optional<User> cachedUser = userCacheService.getCachedUser(2L);
        assertThat(cachedUser).isPresent();
        
        // Wait for expiration and verify cache miss
        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(() -> {
                Optional<User> expiredUser = userCacheService.getCachedUser(2L);
                assertThat(expiredUser).isEmpty();
            });
    }
    
    @Test
    void shouldCacheMultipleUsers() {
        // Given
        List<User> users = List.of(
            User.builder()
                .id(1L)
                .name("Alice")
                .email("alice@example.com")
                .age(25)
                .department("Engineering")
                .build(),
            User.builder()
                .id(2L)
                .name("Bob")
                .email("bob@example.com")
                .age(30)
                .department("Sales")
                .build(),
            User.builder()
                .id(3L)
                .name("Charlie")
                .email("charlie@example.com")
                .age(35)
                .department("Marketing")
                .build()
        );
        
        // When
        users.forEach(userCacheService::cacheUser);
        
        // Then
        users.forEach(user -> {
            Optional<User> cachedUser = userCacheService.getCachedUser(user.getId());
            assertThat(cachedUser).isPresent();
            assertThat(cachedUser.get().getName()).isEqualTo(user.getName());
        });
    }
    
    @Test
    void shouldInvalidateCache() {
        // Given
        User user = User.builder()
            .id(4L)
            .name("David Wilson")
            .email("david.wilson@example.com")
            .age(32)
            .department("HR")
            .build();
        
        userCacheService.cacheUser(user);
        
        // Verify cached
        Optional<User> cachedUser = userCacheService.getCachedUser(4L);
        assertThat(cachedUser).isPresent();
        
        // When
        userCacheService.evictUser(4L);
        
        // Then
        Optional<User> evictedUser = userCacheService.getCachedUser(4L);
        assertThat(evictedUser).isEmpty();
    }
    
    @Test
    void shouldCacheUsersByDepartment() {
        // Given
        List<User> engineeringUsers = List.of(
            User.builder()
                .id(1L)
                .name("Engineer 1")
                .email("eng1@example.com")
                .age(28)
                .department("Engineering")
                .build(),
            User.builder()
                .id(2L)
                .name("Engineer 2")
                .email("eng2@example.com")
                .age(32)
                .department("Engineering")
                .build()
        );
        
        // When
        userCacheService.cacheUsersByDepartment("Engineering", engineeringUsers);
        
        // Then
        Optional<List<User>> cachedUsers = userCacheService.getCachedUsersByDepartment("Engineering");
        assertThat(cachedUsers).isPresent();
        assertThat(cachedUsers.get()).hasSize(2);
        assertThat(cachedUsers.get()).allSatisfy(user -> 
            assertThat(user.getDepartment()).isEqualTo("Engineering")
        );
    }
    
    @Test
    void shouldHandleSessionData() {
        // Given
        String sessionId = "session-123";
        SessionData sessionData = new SessionData(
            sessionId,
            1L,
            "john.doe@example.com",
            System.currentTimeMillis()
        );
        
        // When
        userCacheService.cacheSession(sessionId, sessionData, Duration.ofMinutes(30));
        
        // Then
        Optional<SessionData> cachedSession = userCacheService.getSession(sessionId);
        assertThat(cachedSession).isPresent();
        assertThat(cachedSession.get().getUserId()).isEqualTo(1L);
        assertThat(cachedSession.get().getEmail()).isEqualTo("john.doe@example.com");
    }
    
    @Test
    void shouldHandleConcurrentCacheOperations() throws InterruptedException {
        // Given
        int numberOfThreads = 10;
        int usersPerThread = 10;
        
        // When - Multiple threads caching users concurrently
        Thread[] threads = new Thread[numberOfThreads];
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < usersPerThread; j++) {
                    Long userId = (long) (threadId * usersPerThread + j);
                    User user = User.builder()
                        .id(userId)
                        .name("User " + userId)
                        .email("user" + userId + "@example.com")
                        .age(20 + (int) (userId % 40))
                        .department("Dept " + (userId % 5))
                        .build();
                    
                    userCacheService.cacheUser(user);
                }
            });
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }
        
        // Then - Verify all users are cached
        for (int i = 0; i < numberOfThreads * usersPerThread; i++) {
            Optional<User> cachedUser = userCacheService.getCachedUser((long) i);
            assertThat(cachedUser).isPresent();
            assertThat(cachedUser.get().getName()).isEqualTo("User " + i);
        }
    }
    
    @Test
    void shouldMeasureCachePerformance() {
        // Given
        User user = User.builder()
            .id(999L)
            .name("Performance Test User")
            .email("perf@example.com")
            .age(30)
            .department("QA")
            .build();
        
        // When - Measure cache write time
        long writeStartTime = System.currentTimeMillis();
        userCacheService.cacheUser(user);
        long writeEndTime = System.currentTimeMillis();
        
        // When - Measure cache read time
        long readStartTime = System.currentTimeMillis();
        Optional<User> cachedUser = userCacheService.getCachedUser(999L);
        long readEndTime = System.currentTimeMillis();
        
        // Then
        assertThat(cachedUser).isPresent();
        
        long writeTime = writeEndTime - writeStartTime;
        long readTime = readEndTime - readStartTime;
        
        System.out.println("⏱️ Cache write time: " + writeTime + "ms");
        System.out.println("⏱️ Cache read time: " + readTime + "ms");
        
        // Performance assertions (adjust based on your requirements)
        assertThat(writeTime).isLessThan(100); // Write should be under 100ms
        assertThat(readTime).isLessThan(50);   // Read should be under 50ms
    }
    
    @Test
    void shouldCheckRedisConnectionHealth() {
        // When
        boolean isHealthy = userCacheService.isRedisHealthy();
        
        // Then
        assertThat(isHealthy).isTrue();
        
        // Verify we can perform basic operations
        String testKey = "health-check";
        redisTemplate.opsForValue().set(testKey, "OK");
        String value = (String) redisTemplate.opsForValue().get(testKey);
        
        assertThat(value).isEqualTo("OK");
        
        // Cleanup
        redisTemplate.delete(testKey);
    }
    
    // Session Data DTO
    public static class SessionData {
        private String sessionId;
        private Long userId;
        private String email;
        private long createdAt;
        
        public SessionData() {}
        
        public SessionData(String sessionId, Long userId, String email, long createdAt) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.email = email;
            this.createdAt = createdAt;
        }
        
        // Getters and setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public long getCreatedAt() { return createdAt; }
        public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    }
}
