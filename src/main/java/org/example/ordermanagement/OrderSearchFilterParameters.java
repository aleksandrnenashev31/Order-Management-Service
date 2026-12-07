package org.example.ordermanagement;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OrderSearchFilterParameters {
    private LocalDate from;
    private LocalDate to;
    private BigDecimal minPrice;
    private String status;

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public String getStatus() {
        return status;
    }
}
