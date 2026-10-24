package org.example.dbpractice;

import org.example.dbpractice.model.Order;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderRepository repository;

    public OrderController(OrderRepository repository){
        this.repository = repository;
    }

    @GetMapping
    public List<Order> getAllOrders(){
        return repository.loadAll();
    }

    @PostMapping
    public void postOrder(@RequestBody Order order){
        repository.save(order);
    }
}
