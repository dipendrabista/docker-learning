package com.example.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

@Table("users")
public record User(
    @Id Long id,
    
    @NotBlank(message = "Name is required")
    String name,
    
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    String email,
    
    @Min(value = 0, message = "Age must be positive")
    Integer age,
    
    String department,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    // Factory methods
    public static User create(String name, String email, Integer age, String department) {
        return new User(
            null, // ID will be generated
            name,
            email,
            age,
            department,
            true, // Default active
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    public User withId(Long id) {
        return new User(id, name, email, age, department, active, createdAt, LocalDateTime.now());
    }
    
    public User withUpdatedTimestamp() {
        return new User(id, name, email, age, department, active, createdAt, LocalDateTime.now());
    }
    
    public User deactivate() {
        return new User(id, name, email, age, department, false, createdAt, LocalDateTime.now());
    }
}
