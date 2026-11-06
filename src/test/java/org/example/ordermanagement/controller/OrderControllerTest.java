package org.example.ordermanagement.controller;

import org.example.ordermanagement.OrderRepository;
import org.example.ordermanagement.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// если использовать методы репозитория, то тесты получаются не независимыми: они не сработают, пока не пройдут тесты репозитория

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Testcontainers
public class OrderControllerTest {
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:14.24");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry){
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private OrderRepository repository;

    @Nested
    class nonEmptyDB{
        @BeforeEach
        void setupNonEmptyDB(){
            repository.clear();
            repository.save(new Order("Something on DataBase", 1));
        }

        @Test
        void shouldRecordOrder(){
            Order order = new Order("Working Phone", 10);

            ResponseEntity<String> answer = testRestTemplate.postForEntity("/orders", order, String.class);
            assertEquals(HttpStatus.CREATED, answer.getStatusCode());
        }

        @Test
        void shouldSendOrder(){
            ResponseEntity<List<Order>> answer = testRestTemplate.exchange("/orders", HttpMethod.GET, null, new ParameterizedTypeReference<List<Order>>() {});

            assertEquals(HttpStatus.OK, answer.getStatusCode());
            assertNotNull(answer.getBody());
            assertFalse(answer.getBody().isEmpty());
        }
    }

    @Nested
    class emptyDB{
        @BeforeEach
        void clearDB(){
            repository.clear();
        }

        @Test
        void shouldNotSendOrder(){
            ResponseEntity<List<Order>> answer = testRestTemplate.exchange("/orders", HttpMethod.GET, null, new ParameterizedTypeReference<List<Order>>() {});

            assertEquals(HttpStatus.OK, answer.getStatusCode());
            assertNotNull(answer.getBody());
            assertTrue(answer.getBody().isEmpty());
        }
    }

    @Test
    void shouldRejectInvalidOrder(){
        Order order = new Order("Broken Phone", -10);

        ResponseEntity<String> answer = testRestTemplate.postForEntity("/orders", order, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, answer.getStatusCode());
    }
}
