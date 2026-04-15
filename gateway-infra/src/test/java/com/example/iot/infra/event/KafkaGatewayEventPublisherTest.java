package com.example.iot.infra.event;

import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaGatewayEventPublisherTest {
    @Test
    void delegatesToKafkaTemplateWithDeviceKey() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, UnifiedMessage> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaGatewayEventPublisher publisher = new KafkaGatewayEventPublisher(kafkaTemplate, "gateway.events");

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

        publisher.publishUpstream(message);

        verify(kafkaTemplate).send("gateway.events", "dev-1", message);
    }
}
