package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.AlertFactRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ClickHouseAlertFactRepository {
    private final List<AlertFactRecord> store = new CopyOnWriteArrayList<>();

    public void save(AlertFactRecord factRecord) {
        store.add(factRecord);
    }

    public List<AlertFactRecord> findByDeviceId(String deviceId) {
        return store.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
