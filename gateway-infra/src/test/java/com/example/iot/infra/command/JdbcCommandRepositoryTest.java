package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcCommandRepositoryTest {
    @Test
    void savesAndFindsCommandById() {
        JdbcCommandRepository repository = JdbcRepositoryIntegrationSupport.commandRepository();
        CommandRecord record = new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null);

        repository.save(record);

        assertEquals("cmd-1", repository.findById("cmd-1").orElseThrow().commandId());
    }
}
