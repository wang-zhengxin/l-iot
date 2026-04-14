package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultDeviceAuthServiceTest {
    @Test
    void authenticatesEnabledDeviceWithMatchingSecret() {
        DefaultDeviceAuthService service = new DefaultDeviceAuthService(Map.of(
            "PK-1:dev-1",
            new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED)
        ));

        DeviceAuthResult result = service.authenticate(
            new DeviceCredentials("PK-1", "dev-1", "secret-1", "client-1", "127.0.0.1")
        );

        assertTrue(result.success());
    }

    @Test
    void rejectsDisabledDevice() {
        DefaultDeviceAuthService service = new DefaultDeviceAuthService(Map.of(
            "PK-1:dev-2",
            new DeviceRecord("PK-1", "dev-2", "secret-2", false, DeviceStatus.DISABLED)
        ));

        DeviceAuthResult result = service.authenticate(
            new DeviceCredentials("PK-1", "dev-2", "secret-2", "client-2", "127.0.0.1")
        );

        assertFalse(result.success());
    }
}
