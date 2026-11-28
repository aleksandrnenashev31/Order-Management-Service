package org.example.ordermanagement;

import org.example.ordermanagement.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class OrderRepositoryTest extends AbstractIntegrationTest {
    @Autowired
    private OrderRepository repository;

    @Test
    void mustClearNonEmptyAndEmptyDatabase() {
        String sql = "SELECT EXISTS(SELECT 1 FROM orders LIMIT 1)";

        repository.save(new Order("tmpOrder", 10, new BigDecimal(100)));
        assertEquals(Boolean.TRUE, jdbcTemplate.queryForObject(sql, Boolean.class));

        for (int i = 0; i < 2; i++) {
            assertDoesNotThrow(() -> repository.clear());
            assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(sql, Boolean.class));
        }
    }

    @Nested
    class NonEmptyDB {
        @BeforeEach
        void setupNonEmptyDB(){
            jdbcTemplate.update("DELETE FROM orders");
            jdbcTemplate.update(
                    "INSERT INTO orders (product_name, quantity) VALUES ('Something on DataBase', 10)"
            );
        }

        @Test
        void shouldSaveOrderToDatabase(){
            String test_phone_name = "Working phone";
            int test_phone_quantity = 10;
            BigDecimal test_phone_price = new BigDecimal(100);
            repository.save(new Order(test_phone_name, test_phone_quantity, test_phone_price));

            String sql = "SELECT id, product_name, quantity, status, created_at FROM ORDERS WHERE product_name = ?";
            Map<String, Object> row = jdbcTemplate.queryForMap(sql, test_phone_name);

            assertEquals(5, row.size());
            assertEquals(test_phone_name, row.get("product_name"));
            assertEquals(test_phone_quantity, row.get("quantity"));
        }  // далее сделай проверку с исключением на некорректный ввод (service)

        @Test
        void shouldUnloadLeastSomething(){
            assertFalse(repository.loadAll().isEmpty());
        }
    }

    @Nested
    class EmptyDB{
        @BeforeEach
        void setupEmptyDB(){
            jdbcTemplate.update("DELETE FROM orders");
        }

        @Test
        void shouldNotUnloadAnything(){
            assertTrue(repository.loadAll().isEmpty());
        }
    }
}
