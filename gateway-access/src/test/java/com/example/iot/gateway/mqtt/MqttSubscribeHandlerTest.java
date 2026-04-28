package com.example.iot.gateway.mqtt;

import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.mqtt.MqttSubAckMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MqttSubscribeHandlerTest {
    @Test
    void acknowledgesCommandSubscription() {
        EmbeddedChannel channel = MqttGatewayTestChannelFactory.subscribeChannel();

        channel.writeInbound(MqttMessageFixtures.subscribe(7, "/sys/PK-1/dev-1/command/#"));

        MqttSubAckMessage subAckMessage = channel.readOutbound();
        assertNotNull(subAckMessage);
        assertEquals(7, subAckMessage.variableHeader().messageId());
        assertEquals(1, subAckMessage.payload().grantedQoSLevels().size());
        assertEquals(0, subAckMessage.payload().grantedQoSLevels().get(0));
    }
}
