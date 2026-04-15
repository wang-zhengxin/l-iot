package com.example.iot.infra.event;

import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class KafkaGatewayEventPublisherTest {
    @Test
    void publishesUnifiedMessageToConfiguredTopic() {
        KafkaGatewayEventPublisher publisher = KafkaGatewayEventPublisherTestSupport.publisher();

        UnifiedMessage message = UnifiedMessage.builder()
            .messageId("msg-1")
            .traceId("trace-1")
            .productKey("PK-1")
            .deviceId("dev-1")
            .protocolType("MQTT")
            .messageType(MessageType.STATUS_CHANGE)
            .timestamp(Instant.now())
            .payload(Map.of("status", "ONLINE"))
            .direction("INTERNAL")
            .sessionId("s-1")
            .build();

        assertDoesNotThrow(() -> publisher.publishUpstream(message));
    }
}
