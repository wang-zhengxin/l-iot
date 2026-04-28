package com.example.iot.gateway.mqtt;

import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.mqtt.MqttDecoder;
import io.netty.handler.codec.mqtt.MqttEncoder;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MqttGatewayInitializerTest {
    @Test
    void initializerAddsSubscribeHandlerToPipeline() throws Exception {
        SocketChannel channel = mock(SocketChannel.class);
        ChannelPipeline pipeline = mock(ChannelPipeline.class);
        when(channel.pipeline()).thenReturn(pipeline);
        when(pipeline.addLast(any(io.netty.channel.ChannelHandler.class))).thenReturn(pipeline);

        MqttConnectHandler connectHandler = mock(MqttConnectHandler.class);
        MqttPublishHandler publishHandler = mock(MqttPublishHandler.class);
        MqttSubscribeHandler subscribeHandler = new MqttSubscribeHandler();
        MqttGatewayInitializer initializer = new MqttGatewayInitializer(connectHandler, publishHandler, subscribeHandler);
        Method initChannel = MqttGatewayInitializer.class.getDeclaredMethod("initChannel", SocketChannel.class);
        initChannel.setAccessible(true);

        initChannel.invoke(initializer, channel);

        verify(pipeline).addLast(any(MqttDecoder.class));
        verify(pipeline).addLast(MqttEncoder.INSTANCE);
        verify(pipeline).addLast(connectHandler);
        verify(pipeline).addLast(publishHandler);
        verify(pipeline).addLast(subscribeHandler);
    }
}
