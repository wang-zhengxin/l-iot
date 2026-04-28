package com.example.iot.gateway.session;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class GatewaySessionService {
    private final SessionRepository repository;
    private final SessionConflictPolicy conflictPolicy;
    private final GatewayEventPublisher eventPublisher;

    public GatewaySessionService(SessionRepository repository, SessionConflictPolicy conflictPolicy, GatewayEventPublisher eventPublisher) {
        this.repository = repository;
        this.conflictPolicy = conflictPolicy;
        this.eventPublisher = eventPublisher;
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
        publishStatus(session, "ONLINE", "SESSION_REGISTER");
        return session;
    }

    public void unregister(DeviceSession session) {
        repository.findByDeviceId(session.deviceId())
            .filter(current -> current.sessionId().equals(session.sessionId()))
            .ifPresent(current -> {
                repository.deleteByDeviceId(current.deviceId());
                publishStatus(current, "OFFLINE", "SESSION_UNREGISTER");
            });
    }

    private void publishStatus(DeviceSession session, String status, String source) {
        eventPublisher.publishUpstream(
            UnifiedMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .traceId(UUID.randomUUID().toString())
                .productKey(session.productKey())
                .deviceId(session.deviceId())
                .protocolType(session.protocolType())
                .messageType(MessageType.STATUS_CHANGE)
                .timestamp(Instant.now())
                .payload(Map.of("status", status, "source", source))
                .direction("INTERNAL")
                .sessionId(session.sessionId())
                .build()
        );
    }
}
