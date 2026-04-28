package com.example.iot.gateway.mqtt;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttPublishMessage;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@ChannelHandler.Sharable
public final class MqttPublishHandler extends SimpleChannelInboundHandler<MqttPublishMessage> {
    private final MqttTopicTranslator topicTranslator;
    private final GatewayEventPublisher publisher;

    public MqttPublishHandler(MqttTopicTranslator topicTranslator, GatewayEventPublisher publisher) {
        this.topicTranslator = topicTranslator;
        this.publisher = publisher;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttPublishMessage msg) {
        DeviceSession session = ctx.channel().attr(GatewayChannelAttributes.SESSION).get();
        UnifiedMessage unifiedMessage = UnifiedMessage.builder()
            .messageId(UUID.randomUUID().toString())
            .traceId(UUID.randomUUID().toString())
            .productKey(session.productKey())
            .deviceId(session.deviceId())
            .protocolType("MQTT")
            .messageType(topicTranslator.translate(msg.variableHeader().topicName()))
            .timestamp(Instant.now())
            .payload(Map.of("raw", msg.payload().toString(StandardCharsets.UTF_8)))
            .direction("UP")
            .sessionId(session.sessionId())
            .build();
        publisher.publishUpstream(unifiedMessage);
    }
}
