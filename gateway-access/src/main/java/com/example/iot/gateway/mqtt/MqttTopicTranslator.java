package com.example.iot.gateway.mqtt;

import com.example.iot.common.message.MessageType;

public final class MqttTopicTranslator {
    public MessageType translate(String topic) {
        if (topic.endsWith("/property/report")) {
            return MessageType.PROPERTY_REPORT;
        }
        if (topic.endsWith("/event/report")) {
            return MessageType.EVENT_REPORT;
        }
        throw new IllegalArgumentException("UNSUPPORTED_TOPIC");
    }
}
