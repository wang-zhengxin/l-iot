package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceServiceTest {
    @Test
    void storesAndQueriesTraceByDeviceId() {
        TraceService service = new TraceService(new ArrayList<>());
        service.record(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, service.history("dev-1").size());
    }
}
