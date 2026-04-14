package com.example.iot.common.query;

public record TraceSummaryView(
    String traceId,
    String deviceId,
    String eventType,
    String eventCode
) {
}
