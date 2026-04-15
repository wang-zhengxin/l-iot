package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class JdbcCommandRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcCommandRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(CommandRecord record) {
        jdbcTemplate.update(
            "MERGE INTO commands (command_id, trace_id, product_key, device_id, command_name, status, failure_reason) KEY(command_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
            record.commandId(), record.traceId(), record.productKey(), record.deviceId(), record.commandName(), record.status().name(), record.failureReason()
        );
    }

    public Optional<CommandRecord> findById(String commandId) {
        List<CommandRecord> records = jdbcTemplate.query(
            "SELECT command_id, trace_id, product_key, device_id, command_name, status, failure_reason FROM commands WHERE command_id = ?",
            (rs, rowNum) -> new CommandRecord(
                rs.getString("command_id"),
                rs.getString("trace_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("command_name"),
                Map.of(),
                CommandStatus.valueOf(rs.getString("status")),
                Timestamp.from(java.time.Instant.now()).toInstant(),
                null,
                null,
                rs.getString("failure_reason")
            ),
            commandId
        );
        return records.stream().findFirst();
    }

    public List<CommandRecord> findByDeviceId(String deviceId) {
        return jdbcTemplate.query(
            "SELECT command_id, trace_id, product_key, device_id, command_name, status, failure_reason FROM commands WHERE device_id = ?",
            (rs, rowNum) -> new CommandRecord(
                rs.getString("command_id"),
                rs.getString("trace_id"),
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("command_name"),
                Map.of(),
                CommandStatus.valueOf(rs.getString("status")),
                Timestamp.from(java.time.Instant.now()).toInstant(),
                null,
                null,
                rs.getString("failure_reason")
            ),
            deviceId
        );
    }
}
