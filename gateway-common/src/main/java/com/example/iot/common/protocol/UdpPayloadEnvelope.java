package com.example.iot.common.protocol;

public record UdpPayloadEnvelope(
    String productKey,
    String deviceId,
    String payload
) {
}
