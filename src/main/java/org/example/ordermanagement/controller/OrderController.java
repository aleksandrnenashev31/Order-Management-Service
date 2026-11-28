package org.example.ordermanagement.controller;

import org.example.ordermanagement.model.Order;
import org.example.ordermanagement.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {
    OrderService service;

    public OrderController(OrderService service){
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders(){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(service.getAllOrders());
    }

    @PostMapping
    public ResponseEntity<String> postOrder(@RequestBody Order order){
        service.createAndValidateOrder(order);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Запрос принят!");
    }

    @GetMapping("/analytics/summary")
    public ResponseEntity<Map<String, Object>> getAnalytics(){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(service.getAnalytics());  // протестируй
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationException(IllegalArgumentException e){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }
}
