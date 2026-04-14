package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.device.ProductStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceRegistryServiceTest {
    @Test
    void disableMarksExistingDeviceAsDisabled() {
        Map<String, ProductRecord> products = Map.of("PK-1", new ProductRecord("PK-1", "video-monitor", ProductStatus.ENABLED));
        HashMap<String, DeviceRecord> devices = new HashMap<>();
        DeviceRegistryService service = new DeviceRegistryService(products, devices);
        service.register("PK-1", "dev-1", "secret-1");

        DeviceRecord disabled = service.disable("PK-1", "dev-1");

        assertFalse(disabled.enabled());
    }
}
