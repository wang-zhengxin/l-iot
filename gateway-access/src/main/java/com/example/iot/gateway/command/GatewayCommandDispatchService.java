package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.device.service.CommandDispatchResult;

public final class GatewayCommandDispatchService {
    private final JdbcCommandStateRepository commandRepository;
    private final GatewayCommandRouter commandRouter;

    public GatewayCommandDispatchService(JdbcCommandStateRepository commandRepository, GatewayCommandRouter commandRouter) {
        this.commandRepository = commandRepository;
        this.commandRouter = commandRouter;
    }

    public CommandRecord dispatch(CommandRecord commandRecord) {
        CommandDispatchResult result = commandRouter.dispatch(commandRecord);
        commandRepository.save(result.record());
        return result.record();
    }
}
