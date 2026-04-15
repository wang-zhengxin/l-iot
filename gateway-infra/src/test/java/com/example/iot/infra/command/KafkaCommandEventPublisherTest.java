package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaCommandEventPublisherTest {
    @Test
    void delegatesToKafkaTemplateWithDeviceKey() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, CommandRecord> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaCommandEventPublisher publisher = new KafkaCommandEventPublisher(kafkaTemplate, "command.events");
        CommandRecord record = new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.SENT, Instant.now(), Instant.now(), null, null);

        publisher.publish(record);

        verify(kafkaTemplate).send("command.events", "dev-1", record);
    }
}
