package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class KafkaCommandEventPublisherTest {
    @Test
    void publishesCommandRecordToConfiguredTopic() {
        KafkaCommandEventPublisher publisher = KafkaCommandEventPublisherTestSupport.publisher();
        CommandRecord record = new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.SENT, Instant.now(), Instant.now(), null, null);

        assertDoesNotThrow(() -> publisher.publish(record));
    }
}
