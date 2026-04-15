package com.example.iot.common.analytics;

import java.time.Instant;

public record TraceFactRecord(
    String traceId,
    String productKey,
    String deviceId,
    String eventType,
    String eventCode,
    Instant createdAt
) {
}
