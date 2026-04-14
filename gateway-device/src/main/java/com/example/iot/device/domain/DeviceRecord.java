package com.example.iot.device.domain;

import com.example.iot.common.device.DeviceStatus;

public record DeviceRecord(
    String productKey,
    String deviceId,
    String deviceSecret,
    boolean enabled,
    DeviceStatus status
) {
}
