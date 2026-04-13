package com.example.iot.gateway.session;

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
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD);

        service.register(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        service.register(new DeviceSession("dev-1", "PK-1", "s-2", "MQTT", "node-b", Instant.now(), Instant.now(), 2));

        assertEquals("s-2", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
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
}
