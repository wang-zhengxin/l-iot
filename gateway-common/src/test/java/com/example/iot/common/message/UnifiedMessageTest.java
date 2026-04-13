package com.example.iot.common.message;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnifiedMessageTest {
    @Test
    void createsPropertyReportMessage() {
        UnifiedMessage message = UnifiedMessage.builder()
            .messageId("msg-1")
            .traceId("trace-1")
            .productKey("PK-1")
            .deviceId("dev-1")
            .protocolType("MQTT")
            .messageType(MessageType.PROPERTY_REPORT)
            .timestamp(Instant.parse("2026-04-13T00:00:00Z"))
            .payload(Map.of("online", true))
            .build();

        assertEquals(MessageType.PROPERTY_REPORT, message.messageType());
        assertEquals("dev-1", message.deviceId());
    }
}
