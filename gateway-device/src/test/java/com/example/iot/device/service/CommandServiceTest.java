package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandServiceTest {
    @Test
    void createsPendingCommandBeforeDispatch() {
        CommandService service = new CommandService(new java.util.ArrayList<>());

        var command = service.create(new CommandRequest("PK-1", "dev-1", "reboot", Map.of()));

        assertEquals(CommandStatus.PENDING, command.status());
        assertEquals(1, service.history("dev-1").size());
    }
}
