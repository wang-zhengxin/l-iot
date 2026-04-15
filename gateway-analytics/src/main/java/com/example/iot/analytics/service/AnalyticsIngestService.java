package com.example.iot.analytics.service;

import com.example.iot.common.analytics.TraceFactRecord;
import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class AnalyticsIngestService {
    private final List<TraceFactRecord> traceFacts;

    public AnalyticsIngestService(List<TraceFactRecord> traceFacts) {
        this.traceFacts = traceFacts;
    }

    public void ingestTrace(TraceRecord traceRecord) {
        traceFacts.add(new TraceFactRecord(
            traceRecord.traceId(),
            traceRecord.productKey(),
            traceRecord.deviceId(),
            traceRecord.eventType().name(),
            traceRecord.eventCode(),
            traceRecord.createdAt()
        ));
    }

    public List<TraceFactRecord> traceFacts() {
        return List.copyOf(traceFacts);
    }
}
