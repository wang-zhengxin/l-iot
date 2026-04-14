package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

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

    public CommandDispatchResult dispatch(CommandRequest request, Predicate<CommandRecord> dispatcher) {
        CommandRecord pending = create(request);
        boolean dispatched = dispatcher.test(pending);
        CommandRecord updated = new CommandRecord(
            pending.commandId(),
            pending.traceId(),
            pending.productKey(),
            pending.deviceId(),
            pending.commandName(),
            pending.payload(),
            dispatched ? CommandStatus.SENT : CommandStatus.FAILED,
            pending.createdAt(),
            dispatched ? Instant.now() : null,
            null,
            dispatched ? null : "DEVICE_OFFLINE"
        );
        commandStore.remove(pending);
        commandStore.add(updated);
        return new CommandDispatchResult(updated, dispatched);
    }

    public List<CommandRecord> history(String deviceId) {
        return commandStore.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
