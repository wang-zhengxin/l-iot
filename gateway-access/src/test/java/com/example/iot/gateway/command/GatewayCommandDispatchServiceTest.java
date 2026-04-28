package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayCommandDispatchServiceTest {
    @Test
    void marksCommandSentWhenRouterDispatches() throws Exception {
        JdbcTemplate jdbcTemplate = jdbcTemplate();
        JdbcCommandStateRepository commandRepository = new JdbcCommandStateRepository(jdbcTemplate);
        CommandRecord pending = pendingCommand();
        commandRepository.save(pending);
        GatewayCommandRouter router = new GatewayCommandRouter(new FixedSessionRepository(session()), new FixedCommandSender(true));
        GatewayCommandDispatchService service = new GatewayCommandDispatchService(commandRepository, router);

        service.dispatch(pending);

        CommandRecord stored = commandRepository.findById(pending.commandId()).orElseThrow();
        assertEquals(CommandStatus.SENT, stored.status());
        assertEquals(null, stored.failureReason());
    }

    @Test
    void marksCommandFailedWhenRouterReturnsOffline() throws Exception {
        JdbcTemplate jdbcTemplate = jdbcTemplate();
        JdbcCommandStateRepository commandRepository = new JdbcCommandStateRepository(jdbcTemplate);
        CommandRecord pending = pendingCommand();
        commandRepository.save(pending);
        GatewayCommandRouter router = new GatewayCommandRouter(new FixedSessionRepository(null), new FixedCommandSender(true));
        GatewayCommandDispatchService service = new GatewayCommandDispatchService(commandRepository, router);

        service.dispatch(pending);

        CommandRecord stored = commandRepository.findById(pending.commandId()).orElseThrow();
        assertEquals(CommandStatus.FAILED, stored.status());
        assertEquals("DEVICE_OFFLINE", stored.failureReason());
    }

    private static DeviceSession session() {
        return new DeviceSession("dev-1", "PK-1", "session-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);
    }

    private static CommandRecord pendingCommand() {
        return new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "REBOOT", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null);
    }

    private JdbcTemplate jdbcTemplate() throws Exception {
        DataSource dataSource = new DriverManagerDataSource(
            "jdbc:h2:mem:gateway-command-" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1",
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

    private static final class FixedSessionRepository implements SessionRepository {
        private final DeviceSession session;

        private FixedSessionRepository(DeviceSession session) {
            this.session = session;
        }

        @Override
        public Optional<DeviceSession> findByDeviceId(String deviceId) {
            return Optional.ofNullable(session);
        }

        @Override
        public void save(DeviceSession session) {
        }

        @Override
        public void deleteByDeviceId(String deviceId) {
        }
    }

    private static final class FixedCommandSender implements CommandSender {
        private final boolean sendResult;

        private FixedCommandSender(boolean sendResult) {
            this.sendResult = sendResult;
        }

        @Override
        public boolean send(DeviceSession session, CommandRecord commandRecord) {
            return sendResult;
        }
    }
}
