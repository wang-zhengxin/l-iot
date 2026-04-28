package com.example.iot.admin.demo;

import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayEventProjectionServiceTest {
    private final JdbcTemplate jdbcTemplate = jdbcTemplate();

    @Test
    void projectsStatusChangeIntoDeviceStatus() throws Exception {
        DemoProbeDataConfiguration configuration = new DemoProbeDataConfiguration();
        configuration.demoProbeDataSeeder(jdbcTemplate).run();
        GatewayEventProjectionService projectionService = new GatewayEventProjectionService(jdbcTemplate);

        projectionService.project(message(MessageType.STATUS_CHANGE, "trace-status-1", "msg-status-1", Map.of("status", "ONLINE")));

        String status = jdbcTemplate.queryForObject(
            "SELECT status FROM devices WHERE product_key = ? AND device_id = ?",
            String.class,
            "PROBE-DEMO",
            "probe-003"
        );
        assertEquals(DeviceStatus.ONLINE.name(), status);
    }

    @Test
    void projectsPropertyReportIntoTraceRow() throws Exception {
        DemoProbeDataConfiguration configuration = new DemoProbeDataConfiguration();
        configuration.demoProbeDataSeeder(jdbcTemplate).run();
        GatewayEventProjectionService projectionService = new GatewayEventProjectionService(jdbcTemplate);

        projectionService.project(message(MessageType.PROPERTY_REPORT, "trace-prop-1", "msg-prop-1", Map.of("raw", "temperature=23.4")));

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM traces WHERE trace_id = ? AND event_type = ? AND event_code = ?",
            Integer.class,
            "trace-prop-1",
            "MESSAGE",
            "PROPERTY_REPORT"
        );
        assertEquals(1, count);
    }

    @Test
    void projectsOfflineEventIntoOpenAlert() throws Exception {
        DemoProbeDataConfiguration configuration = new DemoProbeDataConfiguration();
        configuration.demoProbeDataSeeder(jdbcTemplate).run();
        GatewayEventProjectionService projectionService = new GatewayEventProjectionService(jdbcTemplate);

        projectionService.project(message(MessageType.EVENT_REPORT, "trace-event-1", "msg-event-1", Map.of("raw", "event=OFFLINE")));

        String alertStatus = jdbcTemplate.queryForObject(
            "SELECT status FROM alerts WHERE alert_id = ?",
            String.class,
            "alert-trace-event-1"
        );
        assertEquals(AlertStatus.OPEN.name(), alertStatus);
    }

    private UnifiedMessage message(MessageType type, String traceId, String messageId, Map<String, Object> payload) {
        return UnifiedMessage.builder()
            .traceId(traceId)
            .messageId(messageId)
            .productKey("PROBE-DEMO")
            .deviceId("probe-003")
            .protocolType("MQTT")
            .messageType(type)
            .timestamp(Instant.now())
            .payload(payload)
            .direction("UP")
            .sessionId("session-1")
            .build();
    }

    private static JdbcTemplate jdbcTemplate() {
        try {
            JdbcTemplate jdbcTemplate = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:projection;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
            String schema = Files.readString(Path.of("../gateway-infra/src/main/resources/schema.sql"));
            for (String statement : schema.split(";")) {
                String sql = statement.trim();
                if (!sql.isEmpty()) {
                    jdbcTemplate.execute(sql);
                }
            }
            return jdbcTemplate;
        } catch (Exception e) {
            throw new IllegalStateException("FAILED_TO_INIT_JDBC_TEMPLATE", e);
        }
    }
}
