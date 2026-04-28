package com.example.iot.gateway.mqtt;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.service.DefaultDeviceAuthService;
import com.example.iot.gateway.command.DeviceChannelRegistry;
import com.example.iot.gateway.session.GatewaySessionService;
import com.example.iot.gateway.session.SessionConflictPolicy;
import com.example.iot.gateway.session.SessionRepository;
import io.netty.channel.embedded.EmbeddedChannel;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class MqttGatewayTestChannelFactory {
    private MqttGatewayTestChannelFactory() {
    }

    static EmbeddedChannel authenticatedChannel() {
        var authService = new DefaultDeviceAuthService(Map.of(
            "PK-1:dev-1",
            new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED)
        ));
        var sessionService = new GatewaySessionService(
            new InMemorySessionRepository(),
            SessionConflictPolicy.REPLACE_OLD,
            message -> { }
        );
        return new EmbeddedChannel(new MqttConnectHandler(authService, sessionService, new DeviceChannelRegistry(), "node-a"));
    }

    static EmbeddedChannel publishChannel(GatewayEventPublisher publisher) {
        EmbeddedChannel channel = new EmbeddedChannel(new MqttPublishHandler(new MqttTopicTranslator(), publisher));
        channel.attr(GatewayChannelAttributes.SESSION).set(
            new DeviceSession("dev-1", "PK-1", "session-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1)
        );
        return channel;
    }

    static EmbeddedChannel subscribeChannel() {
        EmbeddedChannel channel = new EmbeddedChannel(new MqttSubscribeHandler());
        channel.attr(GatewayChannelAttributes.SESSION).set(
            new DeviceSession("dev-1", "PK-1", "session-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1)
        );
        return channel;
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

    static final class CapturingGatewayEventPublisher implements GatewayEventPublisher {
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
