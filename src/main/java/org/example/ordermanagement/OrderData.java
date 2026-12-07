package org.example.ordermanagement;

import java.math.BigDecimal;

public record OrderData(String product_name, Integer quantity, BigDecimal price) {
    public OrderData {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
    }
}
