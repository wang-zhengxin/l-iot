package com.example.iot.gateway.auth;

import com.example.iot.common.auth.DeviceCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcDeviceAuthServiceTest {
    private final JdbcTemplate jdbcTemplate = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:gateway-auth;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
    private final JdbcDeviceAuthService service = new JdbcDeviceAuthService(jdbcTemplate);

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS devices (product_key VARCHAR(64) NOT NULL, device_id VARCHAR(64) NOT NULL, device_secret VARCHAR(128) NOT NULL, enabled BOOLEAN NOT NULL, status VARCHAR(32) NOT NULL, PRIMARY KEY (product_key, device_id))");
        jdbcTemplate.update("DELETE FROM devices");
    }

    @Test
    void authenticatesDeviceStoredInJdbc() {
        jdbcTemplate.update(
            "INSERT INTO devices (product_key, device_id, device_secret, enabled, status) VALUES (?, ?, ?, ?, ?)",
            "PK-1",
            "dev-1",
            "secret-1",
            true,
            "CREATED"
        );

        var result = service.authenticate(new DeviceCredentials("PK-1", "dev-1", "secret-1", "client-1", "127.0.0.1"));

        assertTrue(result.success());
        assertEquals("OK", result.reason());
    }

    @Test
    void rejectsWrongSecretForSeededDevice() {
        jdbcTemplate.update(
            "INSERT INTO devices (product_key, device_id, device_secret, enabled, status) VALUES (?, ?, ?, ?, ?)",
            "PK-1",
            "dev-1",
            "secret-1",
            true,
            "CREATED"
        );

        var result = service.authenticate(new DeviceCredentials("PK-1", "dev-1", "bad-secret", "client-1", "127.0.0.1"));

        assertFalse(result.success());
        assertEquals("BAD_SECRET", result.reason());
    }
}
