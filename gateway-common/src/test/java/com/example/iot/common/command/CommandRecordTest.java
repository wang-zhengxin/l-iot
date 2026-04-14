package com.example.iot.common.command;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandRecordTest {
    @Test
    void createsPendingCommandRecord() {
        CommandRecord record = new CommandRecord(
            "cmd-1",
            "trace-1",
            "PK-1",
            "dev-1",
            "reboot",
            Map.of("delay", 0),
            CommandStatus.PENDING,
            Instant.parse("2026-04-14T00:00:00Z"),
            null,
            null,
            null
        );

        assertEquals(CommandStatus.PENDING, record.status());
        assertEquals("reboot", record.commandName());
    }
}
