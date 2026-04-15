package com.example.iot.infra.alert;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcAlertRepositoryTest {
    @Test
    void savesAndFindsAlertByDeviceId() {
        JdbcAlertRepository repository = JdbcRepositoryIntegrationSupport.alertRepository();
        repository.save(new AlertRecord("alert-1", "rule-1", "PK-1", "dev-1", "OFFLINE", AlertStatus.OPEN, "Matched rule", Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
