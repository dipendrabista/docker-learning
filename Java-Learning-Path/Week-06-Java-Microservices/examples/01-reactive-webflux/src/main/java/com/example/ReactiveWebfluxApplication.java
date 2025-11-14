package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@SpringBootApplication
@EnableR2dbcRepositories
public class ReactiveWebfluxApplication {
    
    public static void main(String[] args) {
        System.out.println("🌊 Starting Reactive WebFlux Application...");
        SpringApplication.run(ReactiveWebfluxApplication.class, args);
        System.out.println("✅ Reactive WebFlux Application started successfully!");
    }
}
