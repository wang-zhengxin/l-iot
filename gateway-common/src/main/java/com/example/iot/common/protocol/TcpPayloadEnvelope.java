package com.example.iot.common.protocol;

public record TcpPayloadEnvelope(
    String productKey,
    String deviceId,
    String payload
) {
}
