package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.AlertFactRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClickHouseAlertFactRepositoryTest {
    @Test
    void savesAlertFact() {
        ClickHouseAlertFactRepository repository = ClickHouseTestSupport.alertRepository();
        repository.save(new AlertFactRecord("alert-1", "PK-1", "dev-1", "OFFLINE", "OPEN", Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
