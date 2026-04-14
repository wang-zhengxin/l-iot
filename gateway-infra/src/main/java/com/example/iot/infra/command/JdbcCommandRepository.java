package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class JdbcCommandRepository {
    private final Map<String, CommandRecord> store = new ConcurrentHashMap<>();

    public void save(CommandRecord record) {
        store.put(record.commandId(), record);
    }

    public Optional<CommandRecord> findById(String commandId) {
        return Optional.ofNullable(store.get(commandId));
    }
}
