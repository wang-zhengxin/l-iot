package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import org.springframework.kafka.core.KafkaTemplate;

public final class KafkaCommandEventPublisher {
    private final KafkaTemplate<String, CommandRecord> kafkaTemplate;
    private final String topic;

    public KafkaCommandEventPublisher(KafkaTemplate<String, CommandRecord> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(CommandRecord commandRecord) {
        kafkaTemplate.send(topic, commandRecord.deviceId(), commandRecord);
    }
}
