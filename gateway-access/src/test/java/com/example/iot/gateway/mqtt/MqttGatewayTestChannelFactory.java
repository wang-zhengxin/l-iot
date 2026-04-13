package com.example.iot.gateway.mqtt;

import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.service.DefaultDeviceAuthService;
import com.example.iot.gateway.session.GatewaySessionService;
import com.example.iot.gateway.session.SessionConflictPolicy;
import com.example.iot.gateway.session.SessionRepository;
import io.netty.channel.embedded.EmbeddedChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class MqttGatewayTestChannelFactory {
    private MqttGatewayTestChannelFactory() {
    }

    static EmbeddedChannel authenticatedChannel() {
        var authService = new DefaultDeviceAuthService(Map.of(
            "PK-1:dev-1",
            new DeviceRecord("PK-1", "dev-1", "secret-1", true)
        ));
        var sessionService = new GatewaySessionService(new InMemorySessionRepository(), SessionConflictPolicy.REPLACE_OLD);
        return new EmbeddedChannel(new MqttConnectHandler(authService, sessionService, "node-a"));
    }

    private static final class InMemorySessionRepository implements SessionRepository {
        private final Map<String, com.example.iot.common.session.DeviceSession> sessions = new HashMap<>();

        @Override
        public Optional<com.example.iot.common.session.DeviceSession> findByDeviceId(String deviceId) {
            return Optional.ofNullable(sessions.get(deviceId));
        }

        @Override
        public void save(com.example.iot.common.session.DeviceSession session) {
            sessions.put(session.deviceId(), session);
        }

        @Override
        public void deleteByDeviceId(String deviceId) {
            sessions.remove(deviceId);
        }
    }
}
