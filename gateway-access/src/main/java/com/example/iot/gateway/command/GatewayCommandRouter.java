package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.gateway.session.SessionRepository;

public final class GatewayCommandRouter {
    private final SessionRepository sessionRepository;
    private final CommandSender commandSender;

    public GatewayCommandRouter(SessionRepository sessionRepository, CommandSender commandSender) {
        this.sessionRepository = sessionRepository;
        this.commandSender = commandSender;
    }

    public boolean dispatch(CommandRecord commandRecord) {
        return sessionRepository.findByDeviceId(commandRecord.deviceId())
            .map(session -> {
                commandSender.send(session, commandRecord);
                return true;
            })
            .orElse(false);
    }
}
