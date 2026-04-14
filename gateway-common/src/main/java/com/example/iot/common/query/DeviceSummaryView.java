package com.example.iot.common.query;

public record DeviceSummaryView(
    String productKey,
    String deviceId,
    String status,
    boolean enabled
) {
}
