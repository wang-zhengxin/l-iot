package com.example.iot.device.service;

import com.example.iot.device.domain.DeviceRecord;

public record DeviceAuthResult(boolean success, String reason, DeviceRecord deviceRecord) {
    public static DeviceAuthResult success(DeviceRecord deviceRecord) {
        return new DeviceAuthResult(true, "OK", deviceRecord);
    }

    public static DeviceAuthResult failed(String reason) {
        return new DeviceAuthResult(false, reason, null);
    }
}
