package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableKafka
@EnableKafkaStreams
@EnableRetry
@EnableAsync
@EnableScheduling
public class KafkaIntegrationApplication {
    
    public static void main(String[] args) {
        System.out.println("🚀 Starting Kafka Integration Application...");
        SpringApplication.run(KafkaIntegrationApplication.class, args);
        System.out.println("✅ Kafka Integration Application started successfully!");
    }
}
