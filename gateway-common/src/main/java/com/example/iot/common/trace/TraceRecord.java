package com.example.iot.common.trace;

import java.time.Instant;
import java.util.Map;

public record TraceRecord(
    String traceId,
    String messageId,
    String productKey,
    String deviceId,
    TraceEventType eventType,
    String eventCode,
    Map<String, Object> payload,
    Instant createdAt
) {
}
