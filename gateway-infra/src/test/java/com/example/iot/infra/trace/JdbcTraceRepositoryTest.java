package com.example.iot.infra.trace;

import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcTraceRepositoryTest {
    @Test
    void listsAllTraceRecords() {
        JdbcTraceRepository repository = JdbcRepositoryIntegrationSupport.traceRepository();
        repository.save(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, repository.findAll().size());
    }
}
