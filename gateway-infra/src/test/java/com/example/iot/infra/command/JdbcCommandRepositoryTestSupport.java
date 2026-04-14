package com.example.iot.infra.command;

final class JdbcCommandRepositoryTestSupport {
    private JdbcCommandRepositoryTestSupport() {
    }

    static JdbcCommandRepository repository() {
        return new JdbcCommandRepository();
    }
}
