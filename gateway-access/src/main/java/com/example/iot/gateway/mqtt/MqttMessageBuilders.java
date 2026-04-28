package com.example.iot.gateway.mqtt;

import io.netty.handler.codec.mqtt.MqttFixedHeader;
import io.netty.handler.codec.mqtt.MqttMessageIdVariableHeader;
import io.netty.handler.codec.mqtt.MqttMessageType;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttSubAckMessage;
import io.netty.handler.codec.mqtt.MqttSubAckPayload;

import java.util.List;

final class MqttMessageBuilders {
    private MqttMessageBuilders() {
    }

    static MqttSubAckMessage subAck(int messageId, List<Integer> grantedQosLevels) {
        return new MqttSubAckMessage(
            new MqttFixedHeader(MqttMessageType.SUBACK, false, MqttQoS.AT_MOST_ONCE, false, 0),
            MqttMessageIdVariableHeader.from(messageId),
            new MqttSubAckPayload(grantedQosLevels)
        );
    }
}
