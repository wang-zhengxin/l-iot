package com.example.iot.gateway.mqtt;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;

public final class MqttGatewayInitializer extends ChannelInitializer<SocketChannel> {
    private final MqttConnectHandler connectHandler;

    public MqttGatewayInitializer(MqttConnectHandler connectHandler) {
        this.connectHandler = connectHandler;
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline().addLast(connectHandler);
    }
}
