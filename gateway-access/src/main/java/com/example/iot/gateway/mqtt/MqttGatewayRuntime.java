package com.example.iot.gateway.mqtt;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

public final class MqttGatewayRuntime implements DisposableBean {
    private final EventLoopGroup bossGroup = new NioEventLoopGroup(1);
    private final EventLoopGroup workerGroup = new NioEventLoopGroup();
    private final MqttGatewayInitializer initializer;
    private final int port;
    private final boolean autoStart;
    private Channel channel;

    public MqttGatewayRuntime(MqttGatewayInitializer initializer, int port, boolean autoStart) {
        this.initializer = initializer;
        this.port = port;
        this.autoStart = autoStart;
    }

    public synchronized void start() {
        if (!autoStart || channel != null) {
            return;
        }
        try {
            channel = new ServerBootstrap()
                .group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(initializer)
                .bind(port)
                .sync()
                .channel();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("MQTT_RUNTIME_START_INTERRUPTED", e);
        }
    }

    @Override
    public synchronized void destroy() {
        if (channel != null) {
            channel.close();
            channel = null;
        }
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
