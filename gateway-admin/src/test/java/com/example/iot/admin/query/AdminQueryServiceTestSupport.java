package com.example.iot.admin.query;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.device.JdbcDeviceRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

final class AdminQueryServiceTestSupport {
    private static final JdbcTemplate JDBC_TEMPLATE;

    static {
        try {
            DataSource dataSource = new DriverManagerDataSource("jdbc:h2:mem:admin;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
            JDBC_TEMPLATE = new JdbcTemplate(dataSource);
            String schema = Files.readString(Path.of("../gateway-infra/src/main/resources/schema.sql"));
            for (String statement : schema.split(";")) {
                String sql = statement.trim();
                if (!sql.isEmpty()) {
                    JDBC_TEMPLATE.execute(sql);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("FAILED_TO_INIT_ADMIN_TEST_SUPPORT", e);
        }
    }

    private AdminQueryServiceTestSupport() {
    }

    static AdminQueryService service() {
        JdbcDeviceRepository deviceRepository = new JdbcDeviceRepository(JDBC_TEMPLATE);
        deviceRepository.save(new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED));

        JdbcCommandRepository commandRepository = new JdbcCommandRepository(JDBC_TEMPLATE);
        commandRepository.save(new CommandRecord(
            "cmd-1",
            "trace-1",
            "PK-1",
            "dev-1",
            "RESTART",
            Map.of(),
            CommandStatus.SUCCEEDED,
            Instant.now(),
            null,
            null,
            null
        ));

        JdbcAlertRepository alertRepository = new JdbcAlertRepository(JDBC_TEMPLATE);
        alertRepository.save(new AlertRecord("alert-1", "rule-1", "PK-1", "dev-1", "OFFLINE", AlertStatus.OPEN, "Matched rule", Instant.now()));

        JdbcTraceRepository traceRepository = new JdbcTraceRepository(JDBC_TEMPLATE);
        traceRepository.save(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        return new AdminQueryService(deviceRepository, commandRepository, alertRepository, traceRepository, JDBC_TEMPLATE);
    }
}
