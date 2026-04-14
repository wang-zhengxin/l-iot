package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayCommandRouterTest {
    @Test
    void dispatchesCommandWhenDeviceSessionExists() {
        SessionRepository repository = new InMemorySessionRepository(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        CapturingCommandSender sender = new CapturingCommandSender();
        GatewayCommandRouter router = new GatewayCommandRouter(repository, sender);

        boolean dispatched = router.dispatch(new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null));

        assertTrue(dispatched);
        assertTrue(sender.called);
    }

    private static final class InMemorySessionRepository implements SessionRepository {
        private final DeviceSession session;

        private InMemorySessionRepository(DeviceSession session) {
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

    private static final class CapturingCommandSender implements CommandSender {
        private boolean called;

        @Override
        public void send(DeviceSession session, CommandRecord commandRecord) {
            this.called = true;
        }
    }
}
