package com.example.service;

import com.example.model.OrderEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderEventProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderEventProducer.class);
    private static final String ORDER_EVENTS_TOPIC = "order-events";
    
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    @CircuitBreaker(name = "kafka-producer", fallbackMethod = "fallbackSendOrderEvent")
    @Retry(name = "kafka-producer")
    public CompletableFuture<SendResult<String, Object>> sendOrderEvent(OrderEvent orderEvent) {
        logger.info("📤 Sending order event: {} for order: {}", 
            orderEvent.getEventType(), orderEvent.getOrderId());
        
        try {
            // Build message with headers
            Message<OrderEvent> message = MessageBuilder
                .withPayload(orderEvent)
                .setHeader(KafkaHeaders.TOPIC, ORDER_EVENTS_TOPIC)
                .setHeader(KafkaHeaders.KEY, orderEvent.getPartitionKey())
                .setHeader("eventType", orderEvent.getEventType().toString())
                .setHeader("eventId", orderEvent.getEventId())
                .setHeader("source", orderEvent.getSource())
                .setHeader("timestamp", orderEvent.getTimestamp().toString())
                .build();
            
            // Send message asynchronously
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(message);
            
            // Add success callback
            future.whenComplete((result, throwable) -> {
                if (throwable == null) {
                    logger.info("✅ Order event sent successfully: {} to topic: {} partition: {} offset: {}",
                        orderEvent.getEventId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                } else {
                    logger.error("❌ Failed to send order event: {} - Error: {}", 
                        orderEvent.getEventId(), throwable.getMessage());
                }
            });
            
            return future;
            
        } catch (Exception e) {
            logger.error("❌ Exception while sending order event: {} - Error: {}", 
                orderEvent.getEventId(), e.getMessage(), e);
            throw new RuntimeException("Failed to send order event", e);
        }
    }
    
    // Synchronous send for critical events
    public SendResult<String, Object> sendOrderEventSync(OrderEvent orderEvent) {
        logger.info("📤 Sending order event synchronously: {} for order: {}", 
            orderEvent.getEventType(), orderEvent.getOrderId());
        
        try {
            Message<OrderEvent> message = MessageBuilder
                .withPayload(orderEvent)
                .setHeader(KafkaHeaders.TOPIC, ORDER_EVENTS_TOPIC)
                .setHeader(KafkaHeaders.KEY, orderEvent.getPartitionKey())
                .setHeader("eventType", orderEvent.getEventType().toString())
                .setHeader("eventId", orderEvent.getEventId())
                .build();
            
            SendResult<String, Object> result = kafkaTemplate.send(message).get();
            
            logger.info("✅ Order event sent synchronously: {} to partition: {} offset: {}",
                orderEvent.getEventId(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
            
            return result;
            
        } catch (Exception e) {
            logger.error("❌ Failed to send order event synchronously: {} - Error: {}", 
                orderEvent.getEventId(), e.getMessage(), e);
            throw new RuntimeException("Failed to send order event synchronously", e);
        }
    }
    
    // Batch send for multiple events
    public void sendOrderEventsBatch(java.util.List<OrderEvent> orderEvents) {
        logger.info("📦 Sending batch of {} order events", orderEvents.size());
        
        java.util.List<CompletableFuture<SendResult<String, Object>>> futures = 
            new java.util.ArrayList<>();
        
        for (OrderEvent event : orderEvents) {
            futures.add(sendOrderEvent(event));
        }
        
        // Wait for all to complete
        CompletableFuture<Void> allOf = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );
        
        allOf.whenComplete((result, throwable) -> {
            if (throwable == null) {
                logger.info("✅ Batch of {} order events sent successfully", orderEvents.size());
            } else {
                logger.error("❌ Failed to send batch of order events - Error: {}", 
                    throwable.getMessage());
            }
        });
    }
    
    // Send to specific partition
    public CompletableFuture<SendResult<String, Object>> sendOrderEventToPartition(
            OrderEvent orderEvent, int partition) {
        
        logger.info("📤 Sending order event: {} to specific partition: {}", 
            orderEvent.getEventId(), partition);
        
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
            ORDER_EVENTS_TOPIC, 
            partition, 
            orderEvent.getPartitionKey(), 
            orderEvent
        );
        
        future.whenComplete((result, throwable) -> {
            if (throwable == null) {
                logger.info("✅ Order event sent to partition {}: {} offset: {}",
                    partition, orderEvent.getEventId(), result.getRecordMetadata().offset());
            } else {
                logger.error("❌ Failed to send order event to partition {} - Error: {}", 
                    partition, throwable.getMessage());
            }
        });
        
        return future;
    }
    
    // Send transactional event
    @org.springframework.transaction.annotation.Transactional
    public void sendOrderEventTransactional(OrderEvent orderEvent) {
        logger.info("🔒 Sending transactional order event: {} for order: {}", 
            orderEvent.getEventType(), orderEvent.getOrderId());
        
        try {
            kafkaTemplate.executeInTransaction(template -> {
                Message<OrderEvent> message = MessageBuilder
                    .withPayload(orderEvent)
                    .setHeader(KafkaHeaders.TOPIC, ORDER_EVENTS_TOPIC)
                    .setHeader(KafkaHeaders.KEY, orderEvent.getPartitionKey())
                    .setHeader("eventType", orderEvent.getEventType().toString())
                    .setHeader("transactional", "true")
                    .build();
                
                return template.send(message);
            });
            
            logger.info("✅ Transactional order event sent: {}", orderEvent.getEventId());
            
        } catch (Exception e) {
            logger.error("❌ Failed to send transactional order event: {} - Error: {}", 
                orderEvent.getEventId(), e.getMessage(), e);
            throw new RuntimeException("Failed to send transactional order event", e);
        }
    }
    
    // Circuit breaker fallback method
    public CompletableFuture<SendResult<String, Object>> fallbackSendOrderEvent(
            OrderEvent orderEvent, Exception ex) {
        
        logger.warn("🔄 Circuit breaker activated for order event: {} - Reason: {}", 
            orderEvent.getEventId(), ex.getMessage());
        
        // Store event for later retry (could use database, Redis, etc.)
        storeEventForRetry(orderEvent);
        
        // Return completed future with null result
        return CompletableFuture.completedFuture(null);
    }
    
    private void storeEventForRetry(OrderEvent orderEvent) {
        // Implementation for storing failed events for later retry
        // Could use database, Redis, or file system
        logger.info("💾 Storing order event for retry: {}", orderEvent.getEventId());
        
        // For demo purposes, just log it
        // In real implementation, you would store this in a persistent store
    }
    
    // Send with custom headers
    public CompletableFuture<SendResult<String, Object>> sendOrderEventWithHeaders(
            OrderEvent orderEvent, java.util.Map<String, Object> customHeaders) {
        
        logger.info("📤 Sending order event with custom headers: {}", orderEvent.getEventId());
        
        MessageBuilder<OrderEvent> messageBuilder = MessageBuilder
            .withPayload(orderEvent)
            .setHeader(KafkaHeaders.TOPIC, ORDER_EVENTS_TOPIC)
            .setHeader(KafkaHeaders.KEY, orderEvent.getPartitionKey());
        
        // Add custom headers
        customHeaders.forEach(messageBuilder::setHeader);
        
        Message<OrderEvent> message = messageBuilder.build();
        
        return kafkaTemplate.send(message);
    }
    
    // Send with delay (for scheduled events)
    public void sendOrderEventWithDelay(OrderEvent orderEvent, long delayMillis) {
        logger.info("⏰ Scheduling order event: {} with delay: {}ms", 
            orderEvent.getEventId(), delayMillis);
        
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor()
            .schedule(() -> sendOrderEvent(orderEvent), delayMillis, 
                java.util.concurrent.TimeUnit.MILLISECONDS);
    }
    
    // Health check method
    public boolean isKafkaHealthy() {
        try {
            // Simple health check by listing topics
            kafkaTemplate.partitionsFor(ORDER_EVENTS_TOPIC);
            return true;
        } catch (Exception e) {
            logger.error("❌ Kafka health check failed: {}", e.getMessage());
            return false;
        }
    }
}
