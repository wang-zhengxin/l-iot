package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;

public final class RedisSessionRepository implements SessionRepository {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final Duration ttl;

    public RedisSessionRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, Duration ttl) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.ttl = ttl;
    }

    @Override
    public Optional<DeviceSession> findByDeviceId(String deviceId) {
        String json = redisTemplate.opsForValue().get(key(deviceId));
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, DeviceSession.class));
        } catch (Exception e) {
            throw new IllegalStateException("SESSION_DESERIALIZATION_FAILED", e);
        }
    }

    @Override
    public void save(DeviceSession session) {
        try {
            redisTemplate.opsForValue().set(key(session.deviceId()), objectMapper.writeValueAsString(session), ttl);
        } catch (Exception e) {
            throw new IllegalStateException("SESSION_SERIALIZATION_FAILED", e);
        }
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        redisTemplate.delete(key(deviceId));
    }

    private String key(String deviceId) {
        return "gateway:session:" + deviceId;
    }
}
