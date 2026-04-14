package com.example.iot.device.service;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.device.ProductStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceRegistryServiceTest {
    @Test
    void registersDeviceUnderEnabledProduct() {
        DeviceRegistryService service = new DeviceRegistryService(
            Map.of("PK-1", new ProductRecord("PK-1", "video-monitor", ProductStatus.ENABLED)),
            new java.util.HashMap<>()
        );

        DeviceRecord device = service.register("PK-1", "dev-1", "secret-1");

        assertEquals(DeviceStatus.CREATED, device.status());
        assertEquals("PK-1", device.productKey());
    }
}
