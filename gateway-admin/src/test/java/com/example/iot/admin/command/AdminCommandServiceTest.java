package com.example.iot.admin.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.command.KafkaCommandEventPublisher;
import com.example.iot.infra.device.JdbcDeviceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.kafka.core.KafkaTemplate;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminCommandServiceTest {
    @Test
    void createsPendingCommandAndPublishesEvent() throws Exception {
        JdbcTemplate jdbcTemplate = jdbcTemplate();
        JdbcDeviceRepository deviceRepository = new JdbcDeviceRepository(jdbcTemplate);
        deviceRepository.save(new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.ONLINE));
        JdbcCommandRepository commandRepository = new JdbcCommandRepository(jdbcTemplate);
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, CommandRecord> kafkaTemplate = mock(KafkaTemplate.class);
        AdminCommandService service = new AdminCommandService(
            deviceRepository,
            commandRepository,
            new KafkaCommandEventPublisher(kafkaTemplate, "command.events")
        );

        CommandRecord record = service.create(new CommandRequest("PK-1", "dev-1", "REBOOT", Map.of("mode", "safe")));

        CommandRecord stored = commandRepository.findById(record.commandId()).orElseThrow();
        assertEquals(CommandStatus.PENDING, record.status());
        assertEquals("dev-1", record.deviceId());
        assertEquals("REBOOT", record.commandName());
        assertNotNull(record.commandId());
        assertNotNull(record.traceId());
        assertNull(record.failureReason());
        assertEquals(CommandStatus.PENDING, stored.status());
        verify(kafkaTemplate).send(
            eq("command.events"),
            eq("dev-1"),
            argThat(published -> published.commandId().equals(record.commandId())
                && published.status() == CommandStatus.PENDING
                && published.payload().equals(Map.of("mode", "safe")))
        );
    }

    private JdbcTemplate jdbcTemplate() throws Exception {
        DataSource dataSource = new DriverManagerDataSource(
            "jdbc:h2:mem:admin-command-" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1",
            "sa",
            ""
        );
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        String schema = Files.readString(Path.of("../gateway-infra/src/main/resources/schema.sql"));
        for (String statement : schema.split(";")) {
            String sql = statement.trim();
            if (!sql.isEmpty()) {
                jdbcTemplate.execute(sql);
            }
        }
        return jdbcTemplate;
    }
}
