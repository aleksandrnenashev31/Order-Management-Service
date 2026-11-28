package org.example.ordermanagement;

import org.example.ordermanagement.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
public class OrderRepository {
    private final DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public OrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(Order order){
        String sql = "INSERT INTO orders (product_name, quantity, price) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, order.getProductName());
            ps.setInt(2, order.getQuantity());
            ps.setBigDecimal(3, order.getPrice());

            ps.executeUpdate();  // а применить updateStatus?
        } catch (SQLException e){
            throw new RuntimeException("Ошибка при сохранении заказа", e);
        }
    }

    public List<Order> loadAll(){
        String sql = "SELECT * FROM orders";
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
                order.setPrice(rs.getBigDecimal("price"));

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

    @Transactional
    public void updateStatus(Long orderId, String newStatus){
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        int error_code = jdbcTemplate.update(sql, newStatus, orderId);

        sql = "INSERT INTO order_status_history (order_id, new_status) VALUES (?, ?)";
        error_code += jdbcTemplate.update(sql, orderId, newStatus);

        if (error_code != 2) throw new IllegalStateException("Некорректное обновление строк в транзакции");
    }

    public Integer getOrdersRowsCount(){
        String sql = "SELECT COUNT(*) FROM orders";  // проверь все функции на работу с пустой таблицей

        return jdbcTemplate.queryForObject(sql, Integer.class); // а проверки на ошибки запроса?
    }

    public Integer getStoragePrice(){
        String sql = "SELECT COALESCE(SUM(price * quantity), 0) FROM orders";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public BigDecimal getAverageOrderPrice(){
        String sql = "SELECT COALESCE(SUM(price*quantity)*1.0/NULLIF(SUM(quantity),0), 0) FROM orders";

        return jdbcTemplate.queryForObject(sql, BigDecimal.class);
    }

    public Map<String, Long> getOrdersByStatus(){
        String sql = "SELECT status, COUNT(*) AS count FROM orders GROUP BY status";

        return jdbcTemplate.query(sql, rs -> {
            Map<String, Long> hash_map = new HashMap<>();
            while (rs.next()){
                hash_map.put(rs.getString("status"), rs.getLong("count"));
            }
            return hash_map;
        });
    }

    public List<Map<String, Object>> getTopProducts(){
        String sql = "  SELECT product_name AS name, SUM(quantity) AS quantity, SUM(quantity*price) AS totalProductPrice " +
                     "  FROM orders GROUP BY product_name ORDER BY totalProductPrice DESC LIMIT 5";

        return jdbcTemplate.query(sql, rs -> {
           List<Map<String, Object>> topList = new ArrayList<>();
           while (rs.next()){
               Map<String, Object> productDict = new LinkedHashMap<>();
               productDict.put("productName", rs.getString("name"));
               productDict.put("totalQuantity", rs.getBigDecimal("quantity"));
               productDict.put("totalProductPrice", rs.getBigDecimal("totalProductPrice"));

               topList.add(productDict);
           }
           return topList;
        });
    }
}
