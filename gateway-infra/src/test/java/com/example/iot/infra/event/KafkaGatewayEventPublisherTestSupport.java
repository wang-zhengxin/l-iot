package com.example.iot.infra.event;

import com.example.iot.common.message.UnifiedMessage;
import org.springframework.kafka.core.KafkaTemplate;

@SuppressWarnings("unchecked")
final class KafkaGatewayEventPublisherTestSupport {
    private KafkaGatewayEventPublisherTestSupport() {
    }

    static KafkaGatewayEventPublisher publisher() {
        KafkaTemplate<String, UnifiedMessage> kafkaTemplate = (KafkaTemplate<String, UnifiedMessage>) org.mockito.Mockito.mock(KafkaTemplate.class);
        return new KafkaGatewayEventPublisher(kafkaTemplate, "gateway.events");
    }
}
