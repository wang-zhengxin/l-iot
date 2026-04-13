package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.device.domain.DeviceRecord;

import java.util.Map;

public final class DefaultDeviceAuthService implements DeviceAuthService {
    private final Map<String, DeviceRecord> devices;

    public DefaultDeviceAuthService(Map<String, DeviceRecord> devices) {
        this.devices = devices;
    }

    @Override
    public DeviceAuthResult authenticate(DeviceCredentials credentials) {
        DeviceRecord record = devices.get(credentials.productKey() + ":" + credentials.deviceId());
        if (record == null) {
            return DeviceAuthResult.failed("DEVICE_NOT_FOUND");
        }
        if (!record.enabled()) {
            return DeviceAuthResult.failed("DEVICE_DISABLED");
        }
        if (!record.deviceSecret().equals(credentials.deviceSecret())) {
            return DeviceAuthResult.failed("BAD_SECRET");
        }
        return DeviceAuthResult.success(record);
    }
}
