package com.example.iot.infra.trace;

import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

public final class JdbcTraceRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcTraceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(TraceRecord traceRecord) {
        jdbcTemplate.update(
            "MERGE INTO traces (trace_id, message_id, product_key, device_id, event_type, event_code) KEY(trace_id) VALUES (?, ?, ?, ?, ?, ?)",
            traceRecord.traceId(), traceRecord.messageId(), traceRecord.productKey(), traceRecord.deviceId(), traceRecord.eventType().name(), traceRecord.eventCode()
        );
    }

    public List<TraceRecord> findByDeviceId(String deviceId) {
        return jdbcTemplate.query(
            "SELECT trace_id, message_id, product_key, device_id, event_type, event_code FROM traces WHERE device_id = ?",
            (rs, rowNum) -> new TraceRecord(
                rs.getString("trace_id"),
                rs.getString("message_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                TraceEventType.valueOf(rs.getString("event_type")),
                rs.getString("event_code"),
                Map.of(),
                Timestamp.from(java.time.Instant.now()).toInstant()
            ),
            deviceId
        );
    }

    public List<TraceRecord> findAll() {
        return jdbcTemplate.query(
            "SELECT trace_id, message_id, product_key, device_id, event_type, event_code FROM traces",
            (rs, rowNum) -> new TraceRecord(
                rs.getString("trace_id"),
                rs.getString("message_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                TraceEventType.valueOf(rs.getString("event_type")),
                rs.getString("event_code"),
                Map.of(),
                Timestamp.from(java.time.Instant.now()).toInstant()
            )
        );
    }
}
