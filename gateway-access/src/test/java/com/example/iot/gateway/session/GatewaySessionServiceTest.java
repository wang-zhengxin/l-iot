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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewaySessionServiceTest {
    @Test
    void registerPublishesStatusChangeEvent() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, publisher);

        service.register(session("s-1"));

        assertEquals(MessageType.STATUS_CHANGE, publisher.lastMessage().messageType());
        assertEquals("ONLINE", publisher.lastMessage().payload().get("status"));
        assertEquals("SESSION_REGISTER", publisher.lastMessage().payload().get("source"));
    }

    @Test
    void unregisterRemovesMatchingSessionAndPublishesOfflineEvent() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, publisher);
        DeviceSession session = session("s-1");
        repository.save(session);

        service.unregister(session);

        assertTrue(repository.findByDeviceId("dev-1").isEmpty());
        assertEquals(MessageType.STATUS_CHANGE, publisher.lastMessage().messageType());
        assertEquals("OFFLINE", publisher.lastMessage().payload().get("status"));
        assertEquals("SESSION_UNREGISTER", publisher.lastMessage().payload().get("source"));
    }

    @Test
    void unregisterIgnoresStaleSessionWhenNewerSessionExists() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, publisher);
        repository.save(session("s-2"));

        service.unregister(session("s-1"));

        assertEquals("s-2", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
        assertNull(publisher.lastMessage());
    }

    private static DeviceSession session(String sessionId) {
        return new DeviceSession("dev-1", "PK-1", sessionId, "MQTT", "node-a", Instant.now(), Instant.now(), 1);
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
