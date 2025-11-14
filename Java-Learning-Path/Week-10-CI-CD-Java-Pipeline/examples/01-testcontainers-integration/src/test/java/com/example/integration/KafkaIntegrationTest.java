package com.example.integration;

import com.example.model.User;
import com.example.service.UserEventProducer;
import com.example.service.UserEventConsumer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
class KafkaIntegrationTest {
    
    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
            .withEmbeddedZookeeper();
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
    }
    
    @Autowired
    private UserEventProducer userEventProducer;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private KafkaTemplate<String, String> kafkaTemplate;
    private BlockingQueue<String> receivedMessages;
    private KafkaMessageListenerContainer<String, String> container;
    
    @BeforeEach
    void setUp() {
        receivedMessages = new LinkedBlockingQueue<>();
        setupKafkaConsumer();
    }
    
    private void setupKafkaConsumer() {
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group");
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        
        DefaultKafkaConsumerFactory<String, String> consumerFactory = 
            new DefaultKafkaConsumerFactory<>(consumerProps);
        
        ContainerProperties containerProperties = new ContainerProperties("user-events");
        container = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        
        container.setupMessageListener((MessageListener<String, String>) record -> {
            System.out.println("📩 Received message: " + record.value());
            receivedMessages.add(record.value());
        });
        
        container.start();
        ContainerTestUtils.waitForAssignment(container, 1);
        
        // Setup producer
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        
        DefaultKafkaProducerFactory<String, String> producerFactory = 
            new DefaultKafkaProducerFactory<>(producerProps);
        kafkaTemplate = new KafkaTemplate<>(producerFactory);
    }
    
    @Test
    void shouldSendAndReceiveUserCreatedEvent() throws Exception {
        // Given
        User user = User.builder()
            .id(1L)
            .name("John Doe")
            .email("john.doe@example.com")
            .age(30)
            .department("Engineering")
            .build();
        
        UserEvent userEvent = new UserEvent("USER_CREATED", user);
        String eventJson = objectMapper.writeValueAsString(userEvent);
        
        // When
        userEventProducer.sendUserEvent(userEvent);
        
        // Then
        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() -> {
                assertThat(receivedMessages).isNotEmpty();
                String receivedMessage = receivedMessages.poll();
                assertThat(receivedMessage).isNotNull();
                
                UserEvent receivedEvent = objectMapper.readValue(receivedMessage, UserEvent.class);
                assertThat(receivedEvent.getEventType()).isEqualTo("USER_CREATED");
                assertThat(receivedEvent.getUser().getName()).isEqualTo("John Doe");
                assertThat(receivedEvent.getUser().getEmail()).isEqualTo("john.doe@example.com");
            });
    }
    
    @Test
    void shouldHandleMultipleEvents() throws Exception {
        // Given
        User user1 = User.builder()
            .id(1L)
            .name("Alice")
            .email("alice@example.com")
            .age(25)
            .department("Marketing")
            .build();
            
        User user2 = User.builder()
            .id(2L)
            .name("Bob")
            .email("bob@example.com")
            .age(28)
            .department("Sales")
            .build();
        
        UserEvent event1 = new UserEvent("USER_CREATED", user1);
        UserEvent event2 = new UserEvent("USER_CREATED", user2);
        
        // When
        userEventProducer.sendUserEvent(event1);
        userEventProducer.sendUserEvent(event2);
        
        // Then
        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() -> {
                assertThat(receivedMessages).hasSizeGreaterThanOrEqualTo(2);
            });
        
        // Verify first event
        String message1 = receivedMessages.poll();
        UserEvent receivedEvent1 = objectMapper.readValue(message1, UserEvent.class);
        assertThat(receivedEvent1.getUser().getName()).isEqualTo("Alice");
        
        // Verify second event
        String message2 = receivedMessages.poll();
        UserEvent receivedEvent2 = objectMapper.readValue(message2, UserEvent.class);
        assertThat(receivedEvent2.getUser().getName()).isEqualTo("Bob");
    }
    
    @Test
    void shouldHandleUserUpdatedEvent() throws Exception {
        // Given
        User originalUser = User.builder()
            .id(1L)
            .name("John Doe")
            .email("john.doe@example.com")
            .age(30)
            .department("Engineering")
            .build();
            
        User updatedUser = User.builder()
            .id(1L)
            .name("John Doe")
            .email("john.doe@example.com")
            .age(31)
            .department("Senior Engineering")
            .build();
        
        UserEvent updateEvent = new UserEvent("USER_UPDATED", updatedUser);
        
        // When
        userEventProducer.sendUserEvent(updateEvent);
        
        // Then
        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() -> {
                assertThat(receivedMessages).isNotEmpty();
                String receivedMessage = receivedMessages.poll();
                
                UserEvent receivedEvent = objectMapper.readValue(receivedMessage, UserEvent.class);
                assertThat(receivedEvent.getEventType()).isEqualTo("USER_UPDATED");
                assertThat(receivedEvent.getUser().getAge()).isEqualTo(31);
                assertThat(receivedEvent.getUser().getDepartment()).isEqualTo("Senior Engineering");
            });
    }
    
    @Test
    void shouldHandleUserDeletedEvent() throws Exception {
        // Given
        UserEvent deleteEvent = new UserEvent("USER_DELETED", null, 1L);
        
        // When
        userEventProducer.sendUserEvent(deleteEvent);
        
        // Then
        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() -> {
                assertThat(receivedMessages).isNotEmpty();
                String receivedMessage = receivedMessages.poll();
                
                UserEvent receivedEvent = objectMapper.readValue(receivedMessage, UserEvent.class);
                assertThat(receivedEvent.getEventType()).isEqualTo("USER_DELETED");
                assertThat(receivedEvent.getUserId()).isEqualTo(1L);
                assertThat(receivedEvent.getUser()).isNull();
            });
    }
    
    @Test
    void shouldMeasureEventProcessingTime() throws Exception {
        // Given
        User user = User.builder()
            .id(1L)
            .name("Performance Test User")
            .email("perf@example.com")
            .age(30)
            .department("QA")
            .build();
        
        UserEvent event = new UserEvent("USER_CREATED", user);
        
        // When
        long startTime = System.currentTimeMillis();
        userEventProducer.sendUserEvent(event);
        
        String receivedMessage = receivedMessages.poll(5, TimeUnit.SECONDS);
        long endTime = System.currentTimeMillis();
        
        // Then
        assertThat(receivedMessage).isNotNull();
        long processingTime = endTime - startTime;
        assertThat(processingTime).isLessThan(5000); // Should process within 5 seconds
        
        System.out.println("⏱️ Event processing time: " + processingTime + "ms");
    }
    
    // Event DTOs
    public static class UserEvent {
        private String eventType;
        private User user;
        private Long userId;
        private long timestamp;
        
        public UserEvent() {
            this.timestamp = System.currentTimeMillis();
        }
        
        public UserEvent(String eventType, User user) {
            this();
            this.eventType = eventType;
            this.user = user;
            this.userId = user != null ? user.getId() : null;
        }
        
        public UserEvent(String eventType, User user, Long userId) {
            this();
            this.eventType = eventType;
            this.user = user;
            this.userId = userId;
        }
        
        // Getters and setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }
        
        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }
}
