package com.example.iot.gateway.mqtt;

import com.example.iot.common.session.DeviceSession;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.mqtt.MqttConnectMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MqttConnectHandlerTest {
    @Test
    void connectWithValidCredentialsEstablishesSession() {
        EmbeddedChannel channel = MqttGatewayTestChannelFactory.authenticatedChannel();
        MqttConnectMessage connectMessage = MqttMessageFixtures.connect("client-1", "PK-1", "dev-1", "secret-1");

        channel.writeInbound(connectMessage);

        DeviceSession session = channel.attr(GatewayChannelAttributes.SESSION).get();
        assertTrue(channel.isActive());
        assertNotNull(session);
    }
}
