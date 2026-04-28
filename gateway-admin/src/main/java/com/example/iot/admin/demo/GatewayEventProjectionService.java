package com.example.iot.admin.demo;

import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.springframework.jdbc.core.JdbcTemplate;

public final class GatewayEventProjectionService {
    private final JdbcTemplate jdbcTemplate;

    public GatewayEventProjectionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void project(UnifiedMessage message) {
        if (message.messageType() == MessageType.STATUS_CHANGE) {
            projectStatus(message);
            return;
        }
        if (message.messageType() == MessageType.PROPERTY_REPORT) {
            upsertTrace(message, "MESSAGE", MessageType.PROPERTY_REPORT.name());
            return;
        }
        if (message.messageType() == MessageType.EVENT_REPORT) {
            upsertTrace(message, "MESSAGE", MessageType.EVENT_REPORT.name());
            projectAlert(message);
        }
    }

    private void projectStatus(UnifiedMessage message) {
        String status = String.valueOf(message.payload().getOrDefault("status", DeviceStatus.OFFLINE.name()));
        jdbcTemplate.update(
            "UPDATE devices SET status = ? WHERE product_key = ? AND device_id = ?",
            DeviceStatus.valueOf(status).name(),
            message.productKey(),
            message.deviceId()
        );
    }

    private void upsertTrace(UnifiedMessage message, String eventType, String eventCode) {
        int updated = jdbcTemplate.update(
            "UPDATE traces SET message_id = ?, product_key = ?, device_id = ?, event_type = ?, event_code = ? WHERE trace_id = ?",
            message.messageId(),
            message.productKey(),
            message.deviceId(),
            eventType,
            eventCode,
            message.traceId()
        );
        if (updated == 0) {
            jdbcTemplate.update(
                "INSERT INTO traces (trace_id, message_id, product_key, device_id, event_type, event_code) VALUES (?, ?, ?, ?, ?, ?)",
                message.traceId(),
                message.messageId(),
                message.productKey(),
                message.deviceId(),
                eventType,
                eventCode
            );
        }
    }

    private void projectAlert(UnifiedMessage message) {
        String raw = String.valueOf(message.payload().getOrDefault("raw", ""));
        if (!raw.contains("OFFLINE")) {
            return;
        }
        String alertId = "alert-" + message.traceId();
        int updated = jdbcTemplate.update(
            "UPDATE alerts SET rule_id = ?, product_key = ?, device_id = ?, alert_code = ?, status = ?, message = ? WHERE alert_id = ?",
            "rule-probe-offline",
            message.productKey(),
            message.deviceId(),
            "OFFLINE",
            AlertStatus.OPEN.name(),
            raw,
            alertId
        );
        if (updated == 0) {
            jdbcTemplate.update(
                "INSERT INTO alerts (alert_id, rule_id, product_key, device_id, alert_code, status, message) VALUES (?, ?, ?, ?, ?, ?, ?)",
                alertId,
                "rule-probe-offline",
                message.productKey(),
                message.deviceId(),
                "OFFLINE",
                AlertStatus.OPEN.name(),
                raw
            );
        }
    }
}
