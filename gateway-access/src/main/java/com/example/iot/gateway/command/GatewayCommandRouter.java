package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.gateway.session.SessionRepository;
import com.example.iot.device.service.CommandDispatchResult;

import java.time.Instant;

public final class GatewayCommandRouter {
    private final SessionRepository sessionRepository;
    private final CommandSender commandSender;

    public GatewayCommandRouter(SessionRepository sessionRepository, CommandSender commandSender) {
        this.sessionRepository = sessionRepository;
        this.commandSender = commandSender;
    }

    public CommandDispatchResult dispatch(CommandRecord commandRecord) {
        return sessionRepository.findByDeviceId(commandRecord.deviceId())
            .map(session -> commandSender.send(session, commandRecord)
                ? new CommandDispatchResult(sent(commandRecord), true)
                : new CommandDispatchResult(failed(commandRecord, "COMMAND_SEND_FAILED"), false))
            .orElseGet(() -> new CommandDispatchResult(failed(commandRecord, "DEVICE_OFFLINE"), false));
    }

    private CommandRecord sent(CommandRecord commandRecord) {
        return new CommandRecord(
            commandRecord.commandId(),
            commandRecord.traceId(),
            commandRecord.productKey(),
            commandRecord.deviceId(),
            commandRecord.commandName(),
            commandRecord.payload(),
            CommandStatus.SENT,
            commandRecord.createdAt(),
            Instant.now(),
            commandRecord.ackAt(),
            null
        );
    }

    private CommandRecord failed(CommandRecord commandRecord, String failureReason) {
        return new CommandRecord(
            commandRecord.commandId(),
            commandRecord.traceId(),
            commandRecord.productKey(),
            commandRecord.deviceId(),
            commandRecord.commandName(),
            commandRecord.payload(),
            CommandStatus.FAILED,
            commandRecord.createdAt(),
            null,
            commandRecord.ackAt(),
            failureReason
        );
    }
}
