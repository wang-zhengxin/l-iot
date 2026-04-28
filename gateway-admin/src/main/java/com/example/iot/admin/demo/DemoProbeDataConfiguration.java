package com.example.iot.admin.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@ConditionalOnProperty(name = "demo.probe.seed.enabled", havingValue = "true")
public class DemoProbeDataConfiguration {
    @Bean
    CommandLineRunner demoProbeDataSeeder(JdbcTemplate jdbcTemplate) {
        return args -> {
            upsertProduct(jdbcTemplate, "PROBE-DEMO", "Demo Probe Product", "ACTIVE");
            upsertDevice(jdbcTemplate, "PROBE-DEMO", "probe-001", "demo-secret-probe-001", true, "OFFLINE");
            upsertDevice(jdbcTemplate, "PROBE-DEMO", "probe-002", "demo-secret-probe-002", true, "OFFLINE");
            upsertDevice(jdbcTemplate, "PROBE-DEMO", "probe-003", "demo-secret-probe-003", true, "OFFLINE");
        };
    }

    private void upsertProduct(JdbcTemplate jdbcTemplate, String productKey, String productName, String status) {
        int updated = jdbcTemplate.update(
            "UPDATE products SET product_name = ?, status = ? WHERE product_key = ?",
            productName,
            status,
            productKey
        );
        if (updated == 0) {
            jdbcTemplate.update(
                "INSERT INTO products (product_key, product_name, status) VALUES (?, ?, ?)",
                productKey,
                productName,
                status
            );
        }
    }

    private void upsertDevice(JdbcTemplate jdbcTemplate, String productKey, String deviceId, String deviceSecret, boolean enabled, String status) {
        int updated = jdbcTemplate.update(
            "UPDATE devices SET device_secret = ?, enabled = ?, status = ? WHERE product_key = ? AND device_id = ?",
            deviceSecret,
            enabled,
            status,
            productKey,
            deviceId
        );
        if (updated == 0) {
            jdbcTemplate.update(
                "INSERT INTO devices (product_key, device_id, device_secret, enabled, status) VALUES (?, ?, ?, ?, ?)",
                productKey,
                deviceId,
                deviceSecret,
                enabled,
                status
            );
        }
    }
}
