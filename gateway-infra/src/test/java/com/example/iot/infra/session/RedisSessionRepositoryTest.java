package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisSessionRepositoryTest {
    @Test
    void savesAndLoadsSessionByDeviceId() {
        DeviceSession session = new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);
        RedisSessionRepository repository = RedisSessionRepositoryTestSupport.repository();

        repository.save(session);

        assertEquals("s-1", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
    }
}
