package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.CommandFactRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClickHouseCommandFactRepositoryTest {
    @Test
    void savesCommandFact() {
        ClickHouseCommandFactRepository repository = ClickHouseTestSupport.commandRepository();
        repository.save(new CommandFactRecord("cmd-1", "PK-1", "dev-1", "reboot", "SENT", Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
