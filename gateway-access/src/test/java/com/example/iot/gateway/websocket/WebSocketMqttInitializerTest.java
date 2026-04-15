package com.example.iot.gateway.websocket;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class WebSocketMqttInitializerTest {
    @Test
    void websocketInitializerAddsHandshakeHandler() {
        EmbeddedChannel channel = new EmbeddedChannel();
        channel.pipeline().addLast(new WebSocketMqttInitializer());

        assertNotNull(channel.pipeline().get(WebSocketHandshakeHandler.class));
    }
}
