package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedisSessionRepositoryTest {
    @Test
    void savesAndLoadsSessionByDeviceId() {
        RedisSessionRepository repository = RedisSessionRepositoryTestSupport.repository();
        DeviceSession session = new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);

        repository.save(session);

        assertTrue(RedisSessionRepositoryTestSupport.rawValue("dev-1").contains("\"sessionId\":\"s-1\""));
        RedisSessionRepository reloaded = RedisSessionRepositoryTestSupport.repository();
        assertEquals("s-1", reloaded.findByDeviceId("dev-1").orElseThrow().sessionId());
    }
}
