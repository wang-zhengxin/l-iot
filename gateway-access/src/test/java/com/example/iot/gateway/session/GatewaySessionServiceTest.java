package com.example.iot.gateway.session;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewaySessionServiceTest {
    @Test
    void latestLoginReplacesExistingSession() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, publisher);

        service.register(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        service.register(new DeviceSession("dev-1", "PK-1", "s-2", "MQTT", "node-b", Instant.now(), Instant.now(), 2));

        assertEquals("s-2", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
        assertEquals(MessageType.STATUS_CHANGE, publisher.lastMessage().messageType());
        assertEquals("ONLINE", publisher.lastMessage().payload().get("status"));
    }

    private static final class InMemorySessionRepository implements SessionRepository {
        private final Map<String, DeviceSession> sessions = new HashMap<>();

        @Override
        public Optional<DeviceSession> findByDeviceId(String deviceId) {
            return Optional.ofNullable(sessions.get(deviceId));
        }

        @Override
        public void save(DeviceSession session) {
            sessions.put(session.deviceId(), session);
        }

        @Override
        public void deleteByDeviceId(String deviceId) {
            sessions.remove(deviceId);
        }
    }

    private static final class CapturingGatewayEventPublisher implements GatewayEventPublisher {
        private UnifiedMessage lastMessage;

        @Override
        public void publishUpstream(UnifiedMessage message) {
            this.lastMessage = message;
        }

        UnifiedMessage lastMessage() {
            return lastMessage;
        }
    }
}
