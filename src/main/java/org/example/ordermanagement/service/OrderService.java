package org.example.ordermanagement.service;

import org.example.ordermanagement.OrderRepository;
import org.example.ordermanagement.model.Order;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService{
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public void createAndValidateOrder(Order order){
        if (order.getProductName() == null || order.getProductName().trim().isEmpty()){
            throw new IllegalArgumentException("Некорректное имя товара");
        }

        if (order.getQuantity() == null || order.getQuantity() <= 0){
            throw new IllegalArgumentException("Качество товара должно быть не меньше нуля");
        }

        repository.save(order);
    }

    public List<Order> getAllOrders(){
        return repository.loadAll();
    }
}