package com.example.iot.admin.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.command.KafkaCommandEventPublisher;
import com.example.iot.infra.device.JdbcDeviceRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminCommandService {
    private final JdbcDeviceRepository deviceRepository;
    private final JdbcCommandRepository commandRepository;
    private final KafkaCommandEventPublisher commandEventPublisher;

    public AdminCommandService(
        JdbcDeviceRepository deviceRepository,
        JdbcCommandRepository commandRepository,
        KafkaCommandEventPublisher commandEventPublisher
    ) {
        this.deviceRepository = deviceRepository;
        this.commandRepository = commandRepository;
        this.commandEventPublisher = commandEventPublisher;
    }

    public CommandRecord create(CommandRequest request) {
        deviceRepository.find(request.productKey(), request.deviceId())
            .filter(device -> device.enabled())
            .orElseThrow(() -> new IllegalArgumentException("DEVICE_NOT_AVAILABLE"));

        CommandRecord record = new CommandRecord(
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            request.productKey(),
            request.deviceId(),
            request.commandName(),
            request.payload() == null ? Map.of() : request.payload(),
            CommandStatus.PENDING,
            Instant.now(),
            null,
            null,
            null
        );
        commandRepository.save(record);
        commandEventPublisher.publish(record);
        return record;
    }
}
