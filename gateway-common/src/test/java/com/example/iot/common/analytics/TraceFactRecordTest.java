package com.example.iot.common.analytics;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceFactRecordTest {
    @Test
    void createsAnalyticalTraceFact() {
        TraceFactRecord fact = new TraceFactRecord("trace-1", "PK-1", "dev-1", "STATUS", "ONLINE", Instant.parse("2026-04-15T00:00:00Z"));

        assertEquals("dev-1", fact.deviceId());
        assertEquals("ONLINE", fact.eventCode());
    }
}
