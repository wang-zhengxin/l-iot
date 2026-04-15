package com.example.iot.infra.device;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcDeviceRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcDeviceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(DeviceRecord record) {
        jdbcTemplate.update(
            "MERGE INTO devices (product_key, device_id, device_secret, enabled, status) KEY(product_key, device_id) VALUES (?, ?, ?, ?, ?)",
            record.productKey(), record.deviceId(), record.deviceSecret(), record.enabled(), record.status().name()
        );
    }

    public Optional<DeviceRecord> find(String productKey, String deviceId) {
        List<DeviceRecord> records = jdbcTemplate.query(
            "SELECT product_key, device_id, device_secret, enabled, status FROM devices WHERE product_key = ? AND device_id = ?",
            (rs, rowNum) -> new DeviceRecord(
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("device_secret"),
                rs.getBoolean("enabled"),
                DeviceStatus.valueOf(rs.getString("status"))
            ),
            productKey,
            deviceId
        );
        return records.stream().findFirst();
    }

    public List<DeviceRecord> findAll() {
        return new ArrayList<>(jdbcTemplate.query(
            "SELECT product_key, device_id, device_secret, enabled, status FROM devices",
            (rs, rowNum) -> new DeviceRecord(
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("device_secret"),
                rs.getBoolean("enabled"),
                DeviceStatus.valueOf(rs.getString("status"))
            )
        ));
    }
}
