package com.example.iot.gateway.mqtt;

import com.example.iot.common.session.DeviceSession;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttSubscribeMessage;

import java.util.List;

@ChannelHandler.Sharable
public final class MqttSubscribeHandler extends SimpleChannelInboundHandler<MqttSubscribeMessage> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttSubscribeMessage msg) {
        DeviceSession session = ctx.channel().attr(GatewayChannelAttributes.SESSION).get();
        boolean allowed = msg.payload().topicSubscriptions().stream()
            .allMatch(subscription -> subscription.topicName().startsWith("/sys/" + session.productKey() + "/" + session.deviceId() + "/command/"));
        if (!allowed) {
            ctx.close();
            return;
        }
        ctx.writeAndFlush(MqttMessageBuilders.subAck(msg.variableHeader().messageId(), List.of(0)));
    }
}
