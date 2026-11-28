package org.example.ordermanagement.service;

import org.example.ordermanagement.AbstractIntegrationTest;
import org.example.ordermanagement.model.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

// А еще нужно сделать валидацию цены и ее тестирование
// бесит, что любое исправление тянет правки сотни тестов
public class OrderServiceTest extends AbstractIntegrationTest {  // это следует реализовать на Mockito
    @Autowired
    private OrderService service;

    @Test
    void shouldSaveOrder(){
        assertDoesNotThrow(() -> service.createAndValidateOrder(new Order("Correct order", 10, new BigDecimal(100))));
    }

    @Test
    void shouldNotSaveOrderWithWrongName(){
        assertThrows(IllegalArgumentException.class, () -> service.createAndValidateOrder(new Order("", 10, new BigDecimal(100))));
    }

    @Test
    void shouldNotSaveOrderWithWrongQuantity(){
        assertThrows(IllegalArgumentException.class, () -> service.createAndValidateOrder(new Order("Correct name", -10, new BigDecimal(100))));
    }

    @Test
    void shouldNotSaveEmptyOrder(){
        assertThrows(IllegalArgumentException.class, () -> service.createAndValidateOrder(new Order()));
    }

    @Test
    void shouldNotSaveOrderWithoutName(){
        Order order = new Order();
        order.setQuantity(10);
        assertThrows(IllegalArgumentException.class, () -> service.createAndValidateOrder(order));
    }
}
