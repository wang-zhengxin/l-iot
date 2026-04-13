package com.example.iot.common.auth;

public record DeviceCredentials(
    String productKey,
    String deviceId,
    String deviceSecret,
    String clientId,
    String remoteAddress
) {
}
