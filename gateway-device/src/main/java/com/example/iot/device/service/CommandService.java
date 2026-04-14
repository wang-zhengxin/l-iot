package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CommandService {
    private final List<CommandRecord> commandStore;

    public CommandService(List<CommandRecord> commandStore) {
        this.commandStore = commandStore;
    }

    public CommandRecord create(CommandRequest request) {
        CommandRecord record = new CommandRecord(
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            request.productKey(),
            request.deviceId(),
            request.commandName(),
            request.payload(),
            CommandStatus.PENDING,
            Instant.now(),
            null,
            null,
            null
        );
        commandStore.add(record);
        return record;
    }

    public List<CommandRecord> history(String deviceId) {
        return commandStore.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
