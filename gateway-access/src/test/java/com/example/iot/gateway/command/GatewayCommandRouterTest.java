package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.service.CommandDispatchResult;
import com.example.iot.gateway.session.SessionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayCommandRouterTest {
    @Test
    void dispatchesCommandWhenDeviceSessionExists() {
        SessionRepository repository = new InMemorySessionRepository(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        CapturingCommandSender sender = new CapturingCommandSender(true);
        GatewayCommandRouter router = new GatewayCommandRouter(repository, sender);

        CommandDispatchResult result = router.dispatch(new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null));

        assertTrue(result.dispatched());
        assertEquals(CommandStatus.SENT, result.record().status());
        assertTrue(sender.called);
    }

    @Test
    void returnsFailedWhenDeviceSessionMissing() {
        SessionRepository repository = new InMemorySessionRepository(null);
        CapturingCommandSender sender = new CapturingCommandSender(true);
        GatewayCommandRouter router = new GatewayCommandRouter(repository, sender);

        CommandDispatchResult result = router.dispatch(new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null));

        assertFalse(result.dispatched());
        assertEquals(CommandStatus.FAILED, result.record().status());
        assertEquals("DEVICE_OFFLINE", result.record().failureReason());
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
        private final boolean sendResult;
        private boolean called;

        private CapturingCommandSender(boolean sendResult) {
            this.sendResult = sendResult;
        }

        @Override
        public boolean send(DeviceSession session, CommandRecord commandRecord) {
            this.called = true;
            return sendResult;
        }
    }
}
