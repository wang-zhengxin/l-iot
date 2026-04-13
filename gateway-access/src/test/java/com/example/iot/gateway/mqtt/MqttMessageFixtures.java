package com.example.iot.gateway.mqtt;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.mqtt.MqttConnectMessage;
import io.netty.handler.codec.mqtt.MqttConnectPayload;
import io.netty.handler.codec.mqtt.MqttConnectVariableHeader;
import io.netty.handler.codec.mqtt.MqttFixedHeader;
import io.netty.handler.codec.mqtt.MqttMessageType;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttPublishVariableHeader;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttVersion;

final class MqttMessageFixtures {
    private MqttMessageFixtures() {
    }

    static MqttConnectMessage connect(String clientId, String productKey, String deviceId, String secret) {
        return new MqttConnectMessage(
            new MqttFixedHeader(MqttMessageType.CONNECT, false, MqttQoS.AT_MOST_ONCE, false, 0),
            new MqttConnectVariableHeader(MqttVersion.MQTT_3_1_1.protocolName(), MqttVersion.MQTT_3_1_1.protocolLevel(), false, false, false, 0, false, true, 60),
            new MqttConnectPayload(clientId, null, null, productKey + ":" + deviceId, secret.getBytes())
        );
    }

    static MqttPublishMessage publish(String topic, String payload) {
        return new MqttPublishMessage(
            new MqttFixedHeader(MqttMessageType.PUBLISH, false, MqttQoS.AT_MOST_ONCE, false, 0),
            new MqttPublishVariableHeader(topic, 1),
            Unpooled.copiedBuffer(payload.getBytes())
        );
    }
}
