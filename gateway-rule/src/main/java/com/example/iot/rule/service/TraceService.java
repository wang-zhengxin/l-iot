package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class TraceService {
    private final List<TraceRecord> traces;

    public TraceService(List<TraceRecord> traces) {
        this.traces = traces;
    }

    public void record(TraceRecord traceRecord) {
        traces.add(traceRecord);
    }

    public List<TraceRecord> history(String deviceId) {
        return traces.stream().filter(trace -> trace.deviceId().equals(deviceId)).toList();
    }
}
