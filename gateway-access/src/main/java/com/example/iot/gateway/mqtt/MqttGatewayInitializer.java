package com.example.iot.gateway.mqtt;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.mqtt.MqttDecoder;
import io.netty.handler.codec.mqtt.MqttEncoder;

public final class MqttGatewayInitializer extends ChannelInitializer<SocketChannel> {
    private final MqttConnectHandler connectHandler;
    private final MqttPublishHandler publishHandler;
    private final MqttSubscribeHandler subscribeHandler;

    public MqttGatewayInitializer(MqttConnectHandler connectHandler, MqttPublishHandler publishHandler, MqttSubscribeHandler subscribeHandler) {
        this.connectHandler = connectHandler;
        this.publishHandler = publishHandler;
        this.subscribeHandler = subscribeHandler;
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline().addLast(new MqttDecoder());
        ch.pipeline().addLast(MqttEncoder.INSTANCE);
        ch.pipeline().addLast(connectHandler);
        ch.pipeline().addLast(publishHandler);
        ch.pipeline().addLast(subscribeHandler);
    }
}
