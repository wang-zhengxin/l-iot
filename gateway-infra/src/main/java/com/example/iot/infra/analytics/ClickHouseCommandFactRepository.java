package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.CommandFactRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ClickHouseCommandFactRepository {
    private final List<CommandFactRecord> store = new CopyOnWriteArrayList<>();

    public void save(CommandFactRecord factRecord) {
        store.add(factRecord);
    }

    public List<CommandFactRecord> findByDeviceId(String deviceId) {
        return store.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
