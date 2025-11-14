package com.example.repository;

import com.example.model.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Long> {
    
    // Find by email
    Mono<User> findByEmail(String email);
    
    // Find active users
    Flux<User> findByActiveTrue();
    
    // Find by department
    Flux<User> findByDepartment(String department);
    
    // Find by age range
    Flux<User> findByAgeBetween(Integer minAge, Integer maxAge);
    
    // Find by name containing (case insensitive)
    Flux<User> findByNameContainingIgnoreCase(String name);
    
    // Custom query to find users by department and active status
    @Query("SELECT * FROM users WHERE department = :department AND active = :active ORDER BY created_at DESC")
    Flux<User> findByDepartmentAndActive(@Param("department") String department, @Param("active") Boolean active);
    
    // Count users by department
    @Query("SELECT COUNT(*) FROM users WHERE department = :department")
    Mono<Long> countByDepartment(@Param("department") String department);
    
    // Find recent users (last 30 days)
    @Query("SELECT * FROM users WHERE created_at >= DATEADD('DAY', -30, CURRENT_TIMESTAMP()) ORDER BY created_at DESC")
    Flux<User> findRecentUsers();
    
    // Deactivate user
    @Query("UPDATE users SET active = false, updated_at = CURRENT_TIMESTAMP() WHERE id = :id")
    Mono<Integer> deactivateUser(@Param("id") Long id);
}
