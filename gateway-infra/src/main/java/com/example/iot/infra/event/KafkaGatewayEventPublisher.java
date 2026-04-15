package com.example.iot.infra.event;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import org.springframework.kafka.core.KafkaTemplate;

public final class KafkaGatewayEventPublisher implements GatewayEventPublisher {
    private final KafkaTemplate<String, UnifiedMessage> kafkaTemplate;
    private final String topic;

    public KafkaGatewayEventPublisher(KafkaTemplate<String, UnifiedMessage> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publishUpstream(UnifiedMessage message) {
        kafkaTemplate.send(topic, message.deviceId(), message);
    }
}
