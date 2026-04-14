package com.example.iot.common.query;

public record CommandSummaryView(
    String commandId,
    String deviceId,
    String commandName,
    String status,
    String failureReason
) {
}
