package com.example.iot.gateway.mqtt;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.service.DeviceAuthService;
import com.example.iot.gateway.session.GatewaySessionService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttConnectMessage;

import java.time.Instant;
import java.util.UUID;

public final class MqttConnectHandler extends SimpleChannelInboundHandler<MqttConnectMessage> {
    private final DeviceAuthService authService;
    private final GatewaySessionService sessionService;
    private final String nodeId;

    public MqttConnectHandler(DeviceAuthService authService, GatewaySessionService sessionService, String nodeId) {
        this.authService = authService;
        this.sessionService = sessionService;
        this.nodeId = nodeId;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttConnectMessage msg) {
        DeviceCredentials credentials = MqttCredentialExtractor.from(msg, ctx.channel().remoteAddress());
        var result = authService.authenticate(credentials);
        if (!result.success()) {
            ctx.close();
            return;
        }
        DeviceSession session = new DeviceSession(
            credentials.deviceId(),
            credentials.productKey(),
            UUID.randomUUID().toString(),
            "MQTT",
            nodeId,
            Instant.now(),
            Instant.now(),
            1L
        );
        sessionService.register(session);
        ctx.channel().attr(GatewayChannelAttributes.SESSION).set(session);
    }
}
