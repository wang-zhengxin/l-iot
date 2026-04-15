package com.example.iot.common.analytics;

import java.time.Instant;

public record AlertFactRecord(
    String alertId,
    String productKey,
    String deviceId,
    String alertCode,
    String status,
    Instant createdAt
) {
}
