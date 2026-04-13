package com.example.iot.gateway.session;

import com.example.iot.common.session.DeviceSession;

public final class GatewaySessionService {
    private final SessionRepository repository;
    private final SessionConflictPolicy conflictPolicy;

    public GatewaySessionService(SessionRepository repository, SessionConflictPolicy conflictPolicy) {
        this.repository = repository;
        this.conflictPolicy = conflictPolicy;
    }

    public DeviceSession register(DeviceSession session) {
        repository.findByDeviceId(session.deviceId()).ifPresent(existing -> {
            if (conflictPolicy == SessionConflictPolicy.REPLACE_OLD) {
                repository.deleteByDeviceId(existing.deviceId());
            } else {
                throw new IllegalStateException("DEVICE_ALREADY_ONLINE");
            }
        });
        repository.save(session);
        return session;
    }
}
