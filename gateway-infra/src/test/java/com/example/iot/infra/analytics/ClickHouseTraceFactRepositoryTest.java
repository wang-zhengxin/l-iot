package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.TraceFactRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClickHouseTraceFactRepositoryTest {
    @Test
    void savesTraceFact() {
        ClickHouseTraceFactRepository repository = ClickHouseTestSupport.traceRepository();
        repository.save(new TraceFactRecord("trace-1", "PK-1", "dev-1", "STATUS", "ONLINE", Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
