package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import org.springframework.kafka.core.KafkaTemplate;

@SuppressWarnings("unchecked")
final class KafkaCommandEventPublisherTestSupport {
    private KafkaCommandEventPublisherTestSupport() {
    }

    static KafkaCommandEventPublisher publisher() {
        KafkaTemplate<String, CommandRecord> kafkaTemplate = (KafkaTemplate<String, CommandRecord>) org.mockito.Mockito.mock(KafkaTemplate.class);
        return new KafkaCommandEventPublisher(kafkaTemplate, "command.events");
    }
}
