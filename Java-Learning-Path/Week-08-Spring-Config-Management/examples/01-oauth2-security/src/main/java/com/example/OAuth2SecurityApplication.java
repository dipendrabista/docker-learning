package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OAuth2SecurityApplication {
    
    public static void main(String[] args) {
        System.out.println("🔐 Starting OAuth2 Security Application...");
        SpringApplication.run(OAuth2SecurityApplication.class, args);
        System.out.println("✅ OAuth2 Security Application started successfully!");
    }
}
