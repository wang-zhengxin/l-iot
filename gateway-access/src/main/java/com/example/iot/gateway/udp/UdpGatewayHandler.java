package com.example.iot.gateway.udp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public final class UdpGatewayHandler extends SimpleChannelInboundHandler<String> {
    private final UdpMessageTranslator translator;

    public UdpGatewayHandler(UdpMessageTranslator translator) {
        this.translator = translator;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        translator.translate(msg);
    }
}
