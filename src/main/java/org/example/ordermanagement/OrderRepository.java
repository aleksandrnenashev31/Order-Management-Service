package org.example.ordermanagement;

import org.example.ordermanagement.model.Order;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class OrderRepository {
    private final DataSource dataSource;

    public OrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(Order order){
        String sql = "INSERT INTO orders (product_name, quantity) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, order.getProductName());
            ps.setInt(2, order.getQuantity());

            ps.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException("Ошибка при сохранении заказа", e);
        }
    }

    public List<Order> loadAll(){
        String sql = "SELECT id, product_name, quantity, status, created_at FROM orders";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()){
                Order order = new Order();
                order.setId(rs.getLong("id"));
                order.setProductName(rs.getString("product_name"));
                order.setQuantity(rs.getInt("quantity"));
                order.setStatus(rs.getString("status"));
                order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                orders.add(order);
            }

        } catch (SQLException e){
            throw new RuntimeException("Ошибка при получении заказов", e);
        }

        return orders;
    }

    public void clear(){
        String sql = "DELETE FROM orders";

        try (Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException("Ошибка при очищении таблицы", e);
        }
    }
}
