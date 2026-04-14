package com.example.iot.infra.trace;

import com.example.iot.common.trace.TraceRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class JdbcTraceRepository {
    private final List<TraceRecord> traces = new CopyOnWriteArrayList<>();

    public void save(TraceRecord traceRecord) {
        traces.add(traceRecord);
    }

    public List<TraceRecord> findByDeviceId(String deviceId) {
        return traces.stream().filter(trace -> trace.deviceId().equals(deviceId)).toList();
    }

    public List<TraceRecord> findAll() {
        return List.copyOf(traces);
    }
}
