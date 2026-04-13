package com.example.iot.device.domain;

public record DeviceRecord(
    String productKey,
    String deviceId,
    String deviceSecret,
    boolean enabled
) {
}
