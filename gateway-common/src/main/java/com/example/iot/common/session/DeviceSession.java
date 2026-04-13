package com.example.iot.common.session;

import java.time.Instant;

public record DeviceSession(
    String deviceId,
    String productKey,
    String sessionId,
    String protocolType,
    String nodeId,
    Instant connectedAt,
    Instant lastSeenAt,
    long version
) {
}
