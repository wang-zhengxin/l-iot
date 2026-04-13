package com.example.iot.gateway.mqtt;

import com.example.iot.common.session.DeviceSession;
import io.netty.util.AttributeKey;

final class GatewayChannelAttributes {
    private GatewayChannelAttributes() {
    }

    static final AttributeKey<DeviceSession> SESSION = AttributeKey.valueOf("gateway.session");
}
