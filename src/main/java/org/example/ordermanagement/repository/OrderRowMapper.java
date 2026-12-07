package org.example.ordermanagement.repository;

import org.example.ordermanagement.model.Order;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class OrderRowMapper implements RowMapper<Order> {

    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        Order row_order = new Order();
        row_order.setId(rs.getLong("id"));
        row_order.setQuantity(rs.getInt("quantity"));
        row_order.setPrice(rs.getBigDecimal("price"));
        row_order.setProductName(rs.getString("product_name"));
        row_order.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

        return row_order;
    }
}
