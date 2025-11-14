# Advanced Java Topics for Senior Developers 🎓☕

> **Enterprise-grade Java development with modern practices**

## 🚀 **Java 17+ Modern Features**

### **Records (Java 14+)**
```java
// Traditional approach
public class PersonOld {
    private final String name;
    private final int age;
    
    public PersonOld(String name, int age) {
        this.name = name;
        this.age = age;
    }
    // getters, equals, hashCode, toString...
}

// Modern approach with Records
public record Person(String name, int age) {
    // Compact constructor for validation
    public Person {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
    }
    
    // Custom methods
    public boolean isAdult() {
        return age >= 18;
    }
}

// Usage in Spring Boot
@RestController
public class PersonController {
    
    @PostMapping("/persons")
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        // Records work seamlessly with Jackson
        return ResponseEntity.ok(person);
    }
}
```

### **Pattern Matching (Java 17+)**
```java
// Enhanced instanceof
public String formatValue(Object obj) {
    return switch (obj) {
        case Integer i -> "Integer: " + i;
        case String s -> "String: " + s.toUpperCase();
        case Person(var name, var age) -> "Person: " + name + " (" + age + ")";
        case null -> "null value";
        default -> "Unknown type: " + obj.getClass().getSimpleName();
    };
}

// Pattern matching in Spring Boot
@Service
public class PaymentProcessor {
    
    public PaymentResult processPayment(PaymentMethod method) {
        return switch (method) {
            case CreditCard(var number, var cvv) -> 
                processCreditCard(number, cvv);
            case PayPal(var email) -> 
                processPayPal(email);
            case BankTransfer(var account, var routing) -> 
                processBankTransfer(account, routing);
        };
    }
}
```

### **Virtual Threads (Java 21)**
```java
@Service
public class VirtualThreadService {
    
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    
    @Async
    public CompletableFuture<String> processAsync(String data) {
        return CompletableFuture.supplyAsync(() -> {
            // CPU-intensive or I/O-bound work
            return processData(data);
        }, executor);
    }
    
    // Spring Boot integration
    @EventListener
    public void handleOrderEvent(OrderCreatedEvent event) {
        // Each event handled in its own virtual thread
        Thread.startVirtualThread(() -> {
            processOrder(event.getOrder());
        });
    }
}

// Configuration for Virtual Threads
@Configuration
public class VirtualThreadConfig {
    
    @Bean
    @Primary
    public TaskExecutor taskExecutor() {
        return new VirtualThreadTaskExecutor("virtual-thread-");
    }
}
```

---

## 🌊 **Spring WebFlux (Reactive Programming)**

### **Reactive Controllers**
```java
@RestController
@RequestMapping("/reactive")
public class ReactiveUserController {
    
    @Autowired
    private ReactiveUserService userService;
    
    @GetMapping("/users")
    public Flux<User> getAllUsers() {
        return userService.findAll()
            .delayElements(Duration.ofMillis(100)) // Simulate delay
            .doOnNext(user -> log.info("Streaming user: {}", user.getName()));
    }
    
    @GetMapping("/users/{id}")
    public Mono<ResponseEntity<User>> getUser(@PathVariable String id) {
        return userService.findById(id)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/users")
    public Mono<User> createUser(@RequestBody Mono<User> userMono) {
        return userMono
            .flatMap(userService::save)
            .doOnSuccess(user -> log.info("Created user: {}", user.getName()));
    }
    
    @GetMapping(value = "/users/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> streamUsers() {
        return userService.findAll()
            .delayElements(Duration.ofSeconds(1))
            .repeat(); // Infinite stream
    }
}
```

### **Reactive Data Access**
```java
// Reactive Repository
@Repository
public interface ReactiveUserRepository extends ReactiveCrudRepository<User, String> {
    
    Flux<User> findByAgeGreaterThan(int age);
    
    @Query("SELECT * FROM users WHERE email = :email")
    Mono<User> findByEmail(String email);
    
    Flux<User> findByNameContainingIgnoreCase(String name);
}

// Reactive Service
@Service
@Transactional
public class ReactiveUserService {
    
    @Autowired
    private ReactiveUserRepository repository;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    public Mono<User> findById(String id) {
        return Mono.fromCallable(() -> redisTemplate.opsForValue().get("user:" + id))
            .cast(User.class)
            .switchIfEmpty(repository.findById(id)
                .doOnNext(user -> redisTemplate.opsForValue().set("user:" + id, user, Duration.ofMinutes(10))));
    }
    
    public Flux<User> findAll() {
        return repository.findAll()
            .filter(user -> user.isActive())
            .sort((u1, u2) -> u1.getName().compareTo(u2.getName()));
    }
    
    public Mono<User> save(User user) {
        return Mono.just(user)
            .map(this::validateUser)
            .flatMap(repository::save)
            .doOnNext(savedUser -> invalidateCache(savedUser.getId()));
    }
}
```

### **WebClient for Reactive HTTP**
```java
@Service
public class ExternalApiService {
    
    private final WebClient webClient;
    
    public ExternalApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
            .baseUrl("https://api.external-service.com")
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }
    
    public Mono<ExternalData> fetchData(String id) {
        return webClient.get()
            .uri("/data/{id}", id)
            .retrieve()
            .onStatus(HttpStatus::is4xxClientError, 
                response -> Mono.error(new ClientException("Not found")))
            .onStatus(HttpStatus::is5xxServerError,
                response -> Mono.error(new ServerException("Server error")))
            .bodyToMono(ExternalData.class)
            .timeout(Duration.ofSeconds(10))
            .retry(3);
    }
    
    public Flux<ExternalData> fetchAllData() {
        return webClient.get()
            .uri("/data")
            .retrieve()
            .bodyToFlux(ExternalData.class)
            .onErrorContinue((throwable, obj) -> 
                log.error("Error processing item: {}", obj, throwable));
    }
}
```

---

## 🧪 **Advanced Testing with TestContainers**

### **Integration Testing**
```java
@SpringBootTest
@Testcontainers
class IntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.redis.host", redis::getHost);
        registry.add("spring.redis.port", redis::getFirstMappedPort);
    }
    
    @Autowired
    private UserService userService;
    
    @Test
    void shouldSaveAndRetrieveUser() {
        // Given
        User user = new User("John Doe", "john@example.com");
        
        // When
        User saved = userService.save(user);
        Optional<User> retrieved = userService.findById(saved.getId());
        
        // Then
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo("John Doe");
    }
}
```

### **Contract Testing with Spring Cloud Contract**
```groovy
// contracts/user_contract.groovy
Contract.make {
    description "should return user by id"
    request {
        method GET()
        url $(regex('/users/[0-9]+'))
        headers {
            contentType(applicationJson())
        }
    }
    response {
        status OK()
        body(
            id: $(anyPositiveInt()),
            name: $(anyNonBlankString()),
            email: $(regex(email()))
        )
        headers {
            contentType(applicationJson())
        }
    }
}
```

```java
// Test implementation
@RestControllerTest(UserController.class)
class UserControllerContractTest {
    
    @MockBean
    private UserService userService;
    
    @Test
    void shouldReturnUserById() {
        // Given
        when(userService.findById(anyLong()))
            .thenReturn(Optional.of(new User(1L, "John Doe", "john@example.com")));
        
        // Contract test will verify the response matches the contract
    }
}
```

---

## 🔐 **Advanced Security with OAuth2 & OIDC**

### **OAuth2 Resource Server**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/public/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/users").hasAuthority("SCOPE_read")
                .requestMatchers(HttpMethod.POST, "/api/users").hasAuthority("SCOPE_write")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            )
            .build();
    }
    
    @Bean
    public JwtDecoder jwtDecoder() {
        return JwtDecoders.fromIssuerLocation("https://your-auth-server.com");
    }
    
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthorityPrefix("SCOPE_");
        authoritiesConverter.setAuthoritiesClaimName("scope");
        
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
}
```

### **Custom JWT Claims**
```java
@Component
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        
        // Custom principal with additional claims
        CustomUserPrincipal principal = new CustomUserPrincipal(
            jwt.getSubject(),
            jwt.getClaimAsString("name"),
            jwt.getClaimAsString("email"),
            jwt.getClaimAsStringList("roles")
        );
        
        return new JwtAuthenticationToken(jwt, authorities, principal);
    }
    
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        List<String> scopes = jwt.getClaimAsStringList("scope");
        List<String> roles = jwt.getClaimAsStringList("roles");
        
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        
        if (scopes != null) {
            scopes.forEach(scope -> authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope)));
        }
        
        if (roles != null) {
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }
        
        return authorities;
    }
}
```

---

## 📊 **Performance Monitoring & APM**

### **Custom Metrics with Micrometer**
```java
@Service
public class OrderService {
    
    private final Counter orderCounter;
    private final Timer orderProcessingTimer;
    private final Gauge activeOrdersGauge;
    
    public OrderService(MeterRegistry meterRegistry) {
        this.orderCounter = Counter.builder("orders.created")
            .description("Number of orders created")
            .tag("service", "order-service")
            .register(meterRegistry);
            
        this.orderProcessingTimer = Timer.builder("order.processing.time")
            .description("Order processing time")
            .register(meterRegistry);
            
        this.activeOrdersGauge = Gauge.builder("orders.active")
            .description("Number of active orders")
            .register(meterRegistry, this, OrderService::getActiveOrderCount);
    }
    
    @Timed(value = "order.creation.time", description = "Time taken to create an order")
    public Order createOrder(OrderRequest request) {
        return Timer.Sample.start(orderProcessingTimer)
            .stop(orderProcessingTimer, () -> {
                Order order = processOrder(request);
                orderCounter.increment(
                    Tags.of(
                        "status", order.getStatus().toString(),
                        "customer.type", order.getCustomer().getType()
                    )
                );
                return order;
            });
    }
    
    private double getActiveOrderCount() {
        // Return current active order count
        return orderRepository.countByStatus(OrderStatus.ACTIVE);
    }
}
```

### **Distributed Tracing**
```java
@RestController
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private Tracer tracer;
    
    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Span span = tracer.nextSpan()
            .name("order-creation")
            .tag("order.type", request.getType())
            .start();
        
        try (Tracer.SpanInScope ws = tracer.withSpanInScope(span)) {
            // Add custom attributes
            span.tag("customer.id", request.getCustomerId());
            span.tag("order.value", request.getTotalValue().toString());
            
            Order order = orderService.createOrder(request);
            
            span.tag("order.id", order.getId().toString());
            span.tag("order.status", order.getStatus().toString());
            
            return ResponseEntity.ok(order);
            
        } catch (Exception e) {
            span.tag("error", true);
            span.tag("error.message", e.getMessage());
            throw e;
        } finally {
            span.end();
        }
    }
}
```

---

## 📋 **Assessment Checklist for Senior Developers**

### **Technical Skills:**
- [ ] **Java 17+ Features:** Records, Pattern Matching, Text Blocks
- [ ] **Virtual Threads:** Understanding and implementation
- [ ] **Reactive Programming:** WebFlux, Reactor patterns
- [ ] **Advanced Testing:** TestContainers, Contract testing
- [ ] **Security:** OAuth2, JWT, RBAC implementation
- [ ] **Performance:** JVM tuning, APM integration, Profiling
- [ ] **Architecture:** Clean Architecture, DDD, CQRS
- [ ] **Monitoring:** Custom metrics, Distributed tracing

### **Practical Projects:**
- [ ] **Reactive Microservice:** WebFlux + R2DBC + Redis
- [ ] **OAuth2 Resource Server:** JWT validation, Custom claims
- [ ] **Performance-Optimized Service:** Virtual threads, Reactive streams
- [ ] **Enterprise Integration:** Kafka, Event sourcing, CQRS

**Ready to implement these advanced topics? Let's enhance the learning path! 🚀**
