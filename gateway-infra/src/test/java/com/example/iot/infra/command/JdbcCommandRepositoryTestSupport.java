package com.example.iot.infra.command;

import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;

final class JdbcCommandRepositoryTestSupport {
    private JdbcCommandRepositoryTestSupport() {
    }

    static JdbcCommandRepository repository() {
        return JdbcRepositoryIntegrationSupport.commandRepository();
    }
}
