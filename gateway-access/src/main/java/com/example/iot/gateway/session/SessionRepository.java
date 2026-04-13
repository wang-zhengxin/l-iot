package com.example.iot.gateway.session;

import com.example.iot.common.session.DeviceSession;

import java.util.Optional;

public interface SessionRepository {
    Optional<DeviceSession> findByDeviceId(String deviceId);

    void save(DeviceSession session);

    void deleteByDeviceId(String deviceId);
}
