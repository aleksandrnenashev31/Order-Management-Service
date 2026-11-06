package org.example.ordermanagement;

import org.example.ordermanagement.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Testcontainers
public class OrderRepositoryTest {
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:14.24");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry){
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private OrderRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Nested
    class nonEmptyDB { // дублирование кода?
        @BeforeEach
        void setupNonEmptyDB(){
            repository.clear();
            repository.save(new Order("Something on DataBase", 1));
        }

        @Test
        void shouldSaveOrderToDatabase(){
            String test_phone_name = "Working phone";
            int test_phone_quantity = 10;
            repository.save(new Order(test_phone_name, test_phone_quantity));

            String sql = "SELECT id, product_name, quantity, status, created_at FROM ORDERS WHERE product_name = ?";
            Map<String, Object> row = jdbcTemplate.queryForMap(sql, test_phone_name);

            assertEquals(5, row.size());
            assertEquals(test_phone_name, row.get("product_name"));
            assertEquals(test_phone_quantity, row.get("quantity"));
        }  // далее сделай проверку с исключение на некорректный ввод, чтение пустой и заполненной таблицы. Нужно ли включать тест save в Nested? добавь тест чистки
    }

    @Nested
    class emptyDB{

    }
}
