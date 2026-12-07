package org.example.ordermanagement.controller;

import org.example.ordermanagement.AbstractIntegrationTest;
import org.example.ordermanagement.repository.OrderRepository;
import org.example.ordermanagement.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// если использовать методы репозитория, то тесты получаются не независимыми: они не сработают, пока не пройдут тесты репозитория
// Нужен order.getDefaultTest, без хардкодинга тестовых значений
public class OrderControllerTest extends AbstractIntegrationTest {
    @Autowired
    private OrderRepository repository;

    @Nested
    class nonEmptyDB{
        @BeforeEach
        void setupNonEmptyDB(){
            repository.clear();
            SQLDataInsertion(Order.getDefaultData());
        }

        @Test
        void shouldRecordOrder(){
            Order order = new Order("Working Phone", 10, new BigDecimal(100));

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
        Order order = new Order("Broken Phone", -10, new BigDecimal(100));

        ResponseEntity<String> answer = testRestTemplate.postForEntity("/orders", order, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, answer.getStatusCode());
    }
}
