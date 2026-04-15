package com.example.iot.gateway.websocket;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;

public final class WebSocketMqttInitializer extends ChannelInitializer<Channel> {
    @Override
    protected void initChannel(Channel ch) {
        ch.pipeline().addLast(new WebSocketHandshakeHandler());
    }
}
