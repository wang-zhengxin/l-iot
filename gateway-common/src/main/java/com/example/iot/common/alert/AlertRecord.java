package com.example.iot.common.alert;

import java.time.Instant;

public record AlertRecord(
    String alertId,
    String ruleId,
    String productKey,
    String deviceId,
    String alertCode,
    AlertStatus status,
    String message,
    Instant createdAt
) {
}
