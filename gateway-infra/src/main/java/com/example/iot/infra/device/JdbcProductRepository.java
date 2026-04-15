package com.example.iot.infra.device;

import com.example.iot.device.domain.ProductRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

public final class JdbcProductRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(ProductRecord record) {
        jdbcTemplate.update(
            "MERGE INTO products (product_key, product_name, status) KEY(product_key) VALUES (?, ?, ?)",
            record.productKey(), record.productName(), record.status().name()
        );
    }

    public Optional<ProductRecord> find(String productKey) {
        List<ProductRecord> records = jdbcTemplate.query(
            "SELECT product_key, product_name, status FROM products WHERE product_key = ?",
            (rs, rowNum) -> new ProductRecord(
                rs.getString("product_key"),
                rs.getString("product_name"),
                com.example.iot.common.device.ProductStatus.valueOf(rs.getString("status"))
            ),
            productKey
        );
        return records.stream().findFirst();
    }
}
