package com.example.iot.gateway.mqtt;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.service.DefaultDeviceAuthService;
import com.example.iot.gateway.command.DeviceChannelRegistry;
import com.example.iot.gateway.session.GatewaySessionService;
import com.example.iot.gateway.session.SessionConflictPolicy;
import com.example.iot.gateway.session.SessionRepository;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.mqtt.MqttConnAckMessage;
import io.netty.handler.codec.mqtt.MqttConnectMessage;
import io.netty.handler.codec.mqtt.MqttConnectReturnCode;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MqttConnectHandlerTest {
    @Test
    void connectWithValidCredentialsEstablishesSession() {
        EmbeddedChannel channel = authenticatedChannel(new InMemorySessionRepository(), new DeviceChannelRegistry());
        MqttConnectMessage connectMessage = MqttMessageFixtures.connect("client-1", "PK-1", "dev-1", "secret-1");

        channel.writeInbound(connectMessage);

        MqttConnAckMessage connAckMessage = channel.readOutbound();
        DeviceSession session = channel.attr(GatewayChannelAttributes.SESSION).get();
        assertTrue(channel.isActive());
        assertNotNull(connAckMessage);
        assertEquals(MqttConnectReturnCode.CONNECTION_ACCEPTED, connAckMessage.variableHeader().connectReturnCode());
        assertNotNull(session);
    }

    @Test
    void closingChannelRemovesRegisteredSessionAndChannel() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        DeviceChannelRegistry channelRegistry = new DeviceChannelRegistry();
        EmbeddedChannel channel = authenticatedChannel(repository, channelRegistry);

        channel.writeInbound(MqttMessageFixtures.connect("client-1", "PK-1", "dev-1", "secret-1"));
        channel.readOutbound();

        assertTrue(repository.findByDeviceId("dev-1").isPresent());
        assertTrue(channelRegistry.findByDeviceId("dev-1").isPresent());

        channel.close();

        assertTrue(repository.findByDeviceId("dev-1").isEmpty());
        assertTrue(channelRegistry.findByDeviceId("dev-1").isEmpty());
    }

    private static EmbeddedChannel authenticatedChannel(SessionRepository repository, DeviceChannelRegistry channelRegistry) {
        var authService = new DefaultDeviceAuthService(Map.of(
            "PK-1:dev-1",
            new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED)
        ));
        var sessionService = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, message -> { });
        return new EmbeddedChannel(new MqttConnectHandler(authService, sessionService, channelRegistry, "node-a"));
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
