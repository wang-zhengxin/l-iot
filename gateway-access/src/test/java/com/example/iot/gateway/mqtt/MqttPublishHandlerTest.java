package com.example.iot.gateway.mqtt;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MqttPublishHandlerTest {
    @Test
    void propertyTopicBecomesUnifiedPropertyReportEvent() {
        MqttGatewayTestChannelFactory.CapturingGatewayEventPublisher publisher = new MqttGatewayTestChannelFactory.CapturingGatewayEventPublisher();
        EmbeddedChannel channel = MqttGatewayTestChannelFactory.publishChannel(publisher);

        channel.writeInbound(MqttMessageFixtures.publish("/sys/PK-1/dev-1/property/report", "{\"online\":true}"));

        assertEquals("PROPERTY_REPORT", publisher.lastMessage().messageType().name());
    }
}
