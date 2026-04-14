package com.example.iot.device.service;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.device.ProductStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;

import java.util.Map;

public final class DeviceRegistryService {
    private final Map<String, ProductRecord> products;
    private final Map<String, DeviceRecord> devices;

    public DeviceRegistryService(Map<String, ProductRecord> products, Map<String, DeviceRecord> devices) {
        this.products = products;
        this.devices = devices;
    }

    public DeviceRecord register(String productKey, String deviceId, String secret) {
        ProductRecord product = products.get(productKey);
        if (product == null || product.status() != ProductStatus.ENABLED) {
            throw new IllegalStateException("PRODUCT_NOT_AVAILABLE");
        }
        DeviceRecord device = new DeviceRecord(productKey, deviceId, secret, true, DeviceStatus.CREATED);
        devices.put(productKey + ":" + deviceId, device);
        return device;
    }

    public DeviceRecord disable(String productKey, String deviceId) {
        DeviceRecord existing = devices.get(productKey + ":" + deviceId);
        DeviceRecord updated = new DeviceRecord(existing.productKey(), existing.deviceId(), existing.deviceSecret(), false, DeviceStatus.DISABLED);
        devices.put(productKey + ":" + deviceId, updated);
        return updated;
    }
}
