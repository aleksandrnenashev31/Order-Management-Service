package org.example.ordermanagement.model;

import org.example.ordermanagement.OrderData;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private Long id;
    private String productName;
    private Integer quantity;
    private String status;
    private LocalDateTime createdAt;
    private BigDecimal price;


    // добавить форматирование в текст
    // добавить пустой конструктор
    public Order(){};

    public Order(String productName, Integer quantity, BigDecimal price){
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }


    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public static OrderData getDefaultData(){
        return new OrderData("Default Order", 10, new BigDecimal(10));
    }
}