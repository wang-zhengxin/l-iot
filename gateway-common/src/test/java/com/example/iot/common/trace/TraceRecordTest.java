package com.example.iot.common.trace;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceRecordTest {
    @Test
    void createsStatusTraceRecord() {
        TraceRecord record = new TraceRecord(
            "trace-1",
            "msg-1",
            "PK-1",
            "dev-1",
            TraceEventType.STATUS,
            "ONLINE",
            Map.of("node", "node-a"),
            Instant.parse("2026-04-14T00:00:00Z")
        );

        assertEquals(TraceEventType.STATUS, record.eventType());
        assertEquals("ONLINE", record.eventCode());
    }
}
