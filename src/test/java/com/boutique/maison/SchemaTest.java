package com.boutique.maison;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class SchemaTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void testSchema() {
        try {
            jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN id RESTART WITH 100");
            System.out.println("SUCCESS RESTARTING USERS ID");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}
