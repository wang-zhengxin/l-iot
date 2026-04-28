package com.example.iot.gateway.mqtt;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.service.DeviceAuthService;
import com.example.iot.gateway.command.DeviceChannelRegistry;
import com.example.iot.gateway.session.GatewaySessionService;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttConnAckMessage;
import io.netty.handler.codec.mqtt.MqttConnAckVariableHeader;
import io.netty.handler.codec.mqtt.MqttConnectMessage;
import io.netty.handler.codec.mqtt.MqttConnectReturnCode;
import io.netty.handler.codec.mqtt.MqttFixedHeader;
import io.netty.handler.codec.mqtt.MqttMessageType;
import io.netty.handler.codec.mqtt.MqttQoS;

import java.time.Instant;
import java.util.UUID;

@ChannelHandler.Sharable
public final class MqttConnectHandler extends SimpleChannelInboundHandler<MqttConnectMessage> {
    private final DeviceAuthService authService;
    private final GatewaySessionService sessionService;
    private final DeviceChannelRegistry channelRegistry;
    private final String nodeId;

    public MqttConnectHandler(
        DeviceAuthService authService,
        GatewaySessionService sessionService,
        DeviceChannelRegistry channelRegistry,
        String nodeId
    ) {
        this.authService = authService;
        this.sessionService = sessionService;
        this.channelRegistry = channelRegistry;
        this.nodeId = nodeId;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttConnectMessage msg) {
        DeviceCredentials credentials = MqttCredentialExtractor.from(msg, ctx.channel().remoteAddress());
        var result = authService.authenticate(credentials);
        if (!result.success()) {
            ctx.writeAndFlush(connAck(MqttConnectReturnCode.CONNECTION_REFUSED_BAD_USER_NAME_OR_PASSWORD))
                .addListener(ChannelFutureListener.CLOSE);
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
        channelRegistry.register(session, ctx.channel());
        ctx.channel().closeFuture().addListener(future -> {
            channelRegistry.unregister(session, ctx.channel());
            sessionService.unregister(session);
        });
        ctx.writeAndFlush(connAck(MqttConnectReturnCode.CONNECTION_ACCEPTED));
    }

    private MqttConnAckMessage connAck(MqttConnectReturnCode returnCode) {
        return new MqttConnAckMessage(
            new MqttFixedHeader(MqttMessageType.CONNACK, false, MqttQoS.AT_MOST_ONCE, false, 0),
            new MqttConnAckVariableHeader(returnCode, false)
        );
    }
}
