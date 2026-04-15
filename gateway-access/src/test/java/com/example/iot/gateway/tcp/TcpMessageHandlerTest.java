package com.example.iot.gateway.tcp;

import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TcpMessageHandlerTest {
    @Test
    void tcpPayloadIsAcceptedByHandler() {
        EmbeddedChannel channel = new EmbeddedChannel(new TcpFrameDecoder(), new TcpMessageHandler());

        channel.writeInbound(Unpooled.copiedBuffer("PK-1:dev-1:{\"temp\":1}".getBytes()));

        assertTrue(channel.isActive());
    }
}
