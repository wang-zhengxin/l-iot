package com.example.iot.common.analytics;

import java.time.Instant;

public record CommandFactRecord(
    String commandId,
    String productKey,
    String deviceId,
    String commandName,
    String status,
    Instant createdAt
) {
}
