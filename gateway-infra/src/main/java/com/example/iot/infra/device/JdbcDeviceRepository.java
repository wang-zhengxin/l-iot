package com.example.iot.infra.device;

import com.example.iot.device.domain.DeviceRecord;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class JdbcDeviceRepository {
    private final Map<String, DeviceRecord> store = new ConcurrentHashMap<>();

    public void save(DeviceRecord record) {
        store.put(record.productKey() + ":" + record.deviceId(), record);
    }

    public Optional<DeviceRecord> find(String productKey, String deviceId) {
        return Optional.ofNullable(store.get(productKey + ":" + deviceId));
    }

    public java.util.List<DeviceRecord> findAll() {
        return new ArrayList<>(store.values());
    }
}
