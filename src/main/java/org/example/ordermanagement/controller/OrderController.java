package org.example.ordermanagement.controller;

import org.example.ordermanagement.model.Order;
import org.example.ordermanagement.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.ordermanagement.OrderSearchFilterParameters;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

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

    @GetMapping("/{id}/history")
    public ResponseEntity<ArrayList<Object>> getHistory(@PathVariable Long id){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(service.getHistory(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Order>> FilteredSearch(OrderSearchFilterParameters parameters){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(service...);

    }

    @PostMapping("/{id}/status")
    public ResponseEntity<String> changeStatusSimulation(@PathVariable Long id, @RequestBody Map<String, String> request){
        String newStatus = request.get("status");
        service.updateStatus(id, newStatus);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Статус заказа обновлен на " + newStatus);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationException(IllegalArgumentException e){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException e){
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }
}
