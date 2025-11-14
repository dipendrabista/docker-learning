package com.example.integration;

import com.example.model.User;
import com.example.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureWebMvc
class PostgreSQLIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("init-postgres.sql");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @LocalServerPort
    private int port;
    
    private String baseUrl;
    
    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/users";
        userRepository.deleteAll();
    }
    
    @Test
    void shouldCreateAndRetrieveUser() throws Exception {
        // Given
        User newUser = User.builder()
            .name("John Doe")
            .email("john.doe@example.com")
            .age(30)
            .department("Engineering")
            .build();
        
        // When - Create user
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(
            objectMapper.writeValueAsString(newUser), 
            headers
        );
        
        var createResponse = restTemplate.postForEntity(baseUrl, request, User.class);
        
        // Then - Verify creation
        assertThat(createResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().getName()).isEqualTo("John Doe");
        assertThat(createResponse.getBody().getId()).isNotNull();
        
        Long userId = createResponse.getBody().getId();
        
        // When - Retrieve user
        var retrieveResponse = restTemplate.getForEntity(baseUrl + "/" + userId, User.class);
        
        // Then - Verify retrieval
        assertThat(retrieveResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(retrieveResponse.getBody()).isNotNull();
        assertThat(retrieveResponse.getBody().getName()).isEqualTo("John Doe");
        assertThat(retrieveResponse.getBody().getEmail()).isEqualTo("john.doe@example.com");
    }
    
    @Test
    void shouldUpdateUser() throws Exception {
        // Given - Create user first
        User existingUser = userRepository.save(User.builder()
            .name("Jane Smith")
            .email("jane.smith@example.com")
            .age(25)
            .department("Marketing")
            .build());
        
        User updateRequest = User.builder()
            .name("Jane Smith-Updated")
            .email("jane.smith@example.com")
            .age(26)
            .department("Engineering")
            .build();
        
        // When
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(
            objectMapper.writeValueAsString(updateRequest), 
            headers
        );
        
        var response = restTemplate.exchange(
            baseUrl + "/" + existingUser.getId(),
            HttpMethod.PUT,
            request,
            User.class
        );
        
        // Then
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Jane Smith-Updated");
        assertThat(response.getBody().getAge()).isEqualTo(26);
        assertThat(response.getBody().getDepartment()).isEqualTo("Engineering");
    }
    
    @Test
    void shouldDeleteUser() {
        // Given
        User existingUser = userRepository.save(User.builder()
            .name("Mike Johnson")
            .email("mike.johnson@example.com")
            .age(35)
            .department("Sales")
            .build());
        
        // When
        restTemplate.delete(baseUrl + "/" + existingUser.getId());
        
        // Then
        var response = restTemplate.getForEntity(baseUrl + "/" + existingUser.getId(), String.class);
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }
    
    @Test
    void shouldHandleValidationErrors() throws Exception {
        // Given - Invalid user (missing required fields)
        User invalidUser = User.builder()
            .age(-5) // Invalid age
            .build();
        
        // When
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(
            objectMapper.writeValueAsString(invalidUser), 
            headers
        );
        
        var response = restTemplate.postForEntity(baseUrl, request, String.class);
        
        // Then
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }
    
    @Test
    void shouldFindUsersByDepartment() {
        // Given
        userRepository.save(User.builder()
            .name("Dev 1")
            .email("dev1@example.com")
            .age(28)
            .department("Engineering")
            .build());
            
        userRepository.save(User.builder()
            .name("Dev 2")
            .email("dev2@example.com")
            .age(32)
            .department("Engineering")
            .build());
            
        userRepository.save(User.builder()
            .name("Sales 1")
            .email("sales1@example.com")
            .age(30)
            .department("Sales")
            .build());
        
        // When
        var response = restTemplate.getForEntity(
            baseUrl + "/department/Engineering", 
            User[].class
        );
        
        // Then
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()).allSatisfy(user -> 
            assertThat(user.getDepartment()).isEqualTo("Engineering")
        );
    }
    
    @Test
    void shouldSearchUsersByName() {
        // Given
        userRepository.save(User.builder()
            .name("John Developer")
            .email("john.dev@example.com")
            .age(28)
            .department("Engineering")
            .build());
            
        userRepository.save(User.builder()
            .name("Jane Developer")
            .email("jane.dev@example.com")
            .age(30)
            .department("Engineering")
            .build());
            
        userRepository.save(User.builder()
            .name("Mike Sales")
            .email("mike.sales@example.com")
            .age(25)
            .department("Sales")
            .build());
        
        // When
        var response = restTemplate.getForEntity(
            baseUrl + "/search?name=Developer", 
            User[].class
        );
        
        // Then
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()).allSatisfy(user -> 
            assertThat(user.getName()).contains("Developer")
        );
    }
}
