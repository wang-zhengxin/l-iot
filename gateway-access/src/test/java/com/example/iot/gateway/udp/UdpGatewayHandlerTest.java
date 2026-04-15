package com.example.iot.gateway.udp;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UdpGatewayHandlerTest {
    @Test
    void udpHandlerAcceptsPayloadString() {
        EmbeddedChannel channel = new EmbeddedChannel(new UdpGatewayHandler(new UdpMessageTranslator()));

        channel.writeInbound("PK-1:dev-1:{\"ping\":true}");

        assertTrue(channel.isActive());
    }
}
