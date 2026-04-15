package com.example.iot.analytics.service;

import com.example.iot.common.analytics.TraceFactRecord;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyticsIngestServiceTest {
    @Test
    void convertsTraceRecordIntoTraceFact() {
        AnalyticsIngestService service = new AnalyticsIngestService(new ArrayList<>());

        service.ingestTrace(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, service.traceFacts().size());
    }
}
