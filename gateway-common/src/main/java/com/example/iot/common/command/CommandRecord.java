package com.example.iot.common.command;

import java.time.Instant;
import java.util.Map;

public record CommandRecord(
    String commandId,
    String traceId,
    String productKey,
    String deviceId,
    String commandName,
    Map<String, Object> payload,
    CommandStatus status,
    Instant createdAt,
    Instant sentAt,
    Instant ackAt,
    String failureReason
) {
}
