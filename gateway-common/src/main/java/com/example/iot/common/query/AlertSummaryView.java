package com.example.iot.common.query;

public record AlertSummaryView(
    String alertId,
    String deviceId,
    String alertCode,
    String status,
    String message
) {
}
