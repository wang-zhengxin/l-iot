package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;

public interface DeviceAuthService {
    DeviceAuthResult authenticate(DeviceCredentials credentials);
}
