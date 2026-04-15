package com.example.iot.infra.alert;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.util.List;

public final class JdbcAlertRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcAlertRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(AlertRecord alertRecord) {
        jdbcTemplate.update(
            "MERGE INTO alerts (alert_id, rule_id, product_key, device_id, alert_code, status, message) KEY(alert_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
            alertRecord.alertId(), alertRecord.ruleId(), alertRecord.productKey(), alertRecord.deviceId(), alertRecord.alertCode(), alertRecord.status().name(), alertRecord.message()
        );
    }

    public List<AlertRecord> findByDeviceId(String deviceId) {
        return jdbcTemplate.query(
            "SELECT alert_id, rule_id, product_key, device_id, alert_code, status, message FROM alerts WHERE device_id = ?",
            (rs, rowNum) -> new AlertRecord(
                rs.getString("alert_id"),
                rs.getString("rule_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("alert_code"),
                AlertStatus.valueOf(rs.getString("status")),
                rs.getString("message"),
                Timestamp.from(java.time.Instant.now()).toInstant()
            ),
            deviceId
        );
    }

    public List<AlertRecord> findAll() {
        return jdbcTemplate.query(
            "SELECT alert_id, rule_id, product_key, device_id, alert_code, status, message FROM alerts",
            (rs, rowNum) -> new AlertRecord(
                rs.getString("alert_id"),
                rs.getString("rule_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("alert_code"),
                AlertStatus.valueOf(rs.getString("status")),
                rs.getString("message"),
                Timestamp.from(java.time.Instant.now()).toInstant()
            )
        );
    }
}
