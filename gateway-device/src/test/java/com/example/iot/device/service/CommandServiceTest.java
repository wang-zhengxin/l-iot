package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandServiceTest {
    @Test
    void dispatchMarksCommandAsSentWhenRouterAcceptsIt() {
        CommandService service = new CommandService(new ArrayList<>());

        CommandDispatchResult result = service.dispatch(
            new CommandRequest("PK-1", "dev-1", "reboot", Map.of()),
            command -> true
        );

        assertTrue(result.dispatched());
        assertEquals("SENT", result.record().status().name());
    }

    @Test
    void dispatchMarksCommandAsFailedWithOfflineReasonWhenRouterRejectsIt() {
        CommandService service = new CommandService(new ArrayList<>());

        CommandDispatchResult result = service.dispatch(
            new CommandRequest("PK-1", "dev-1", "reboot", Map.of()),
            command -> false
        );

        assertFalse(result.dispatched());
        assertEquals("FAILED", result.record().status().name());
        assertEquals("DEVICE_OFFLINE", result.record().failureReason());
    }

    @Test
    void historyReturnsCommandsForDevice() {
        CommandService service = new CommandService(new ArrayList<>());
        service.create(new CommandRequest("PK-1", "dev-1", "reboot", Map.of()));

        assertEquals(1, service.history("dev-1").size());
    }
}
