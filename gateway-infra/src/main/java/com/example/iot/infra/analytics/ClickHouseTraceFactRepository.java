package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.TraceFactRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ClickHouseTraceFactRepository {
    private final List<TraceFactRecord> store = new CopyOnWriteArrayList<>();

    public void save(TraceFactRecord factRecord) {
        store.add(factRecord);
    }

    public List<TraceFactRecord> findByDeviceId(String deviceId) {
        return store.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
