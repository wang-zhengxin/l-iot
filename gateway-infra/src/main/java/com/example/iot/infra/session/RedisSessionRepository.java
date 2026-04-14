package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class RedisSessionRepository implements SessionRepository {
    private final Map<String, DeviceSession> store = new ConcurrentHashMap<>();

    @Override
    public Optional<DeviceSession> findByDeviceId(String deviceId) {
        return Optional.ofNullable(store.get(deviceId));
    }

    @Override
    public void save(DeviceSession session) {
        store.put(session.deviceId(), session);
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        store.remove(deviceId);
    }
}
