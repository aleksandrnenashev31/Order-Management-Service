package org.example.ordermanagement.service;

import org.example.ordermanagement.OrderRepository;
import org.example.ordermanagement.model.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
            throw new IllegalArgumentException("Количество товара должно быть не меньше нуля");
        }

        if (order.getPrice() == null || order.getPrice().compareTo(new BigDecimal(0)) < 0){
            throw new IllegalArgumentException("Цена товара должна быть больше или равна 0");
        }

        repository.save(order);
    }

    public Map<String, Object> getAnalytics(){
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalOrders", repository.getOrdersRowsCount());

        result.put("totalStoragePrice", repository.getStoragePrice());

        result.put("averageOrderPrice", repository.getAverageOrderPrice());

        result.put("ordersByStatus", repository.getOrdersByStatus());

        result.put("topProducts", repository.getTopProducts());
        return result;
    }

    public List<Order> getAllOrders(){
        return repository.loadAll();
    }
}