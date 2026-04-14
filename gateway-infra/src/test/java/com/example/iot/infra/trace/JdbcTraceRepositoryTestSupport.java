package com.example.iot.infra.trace;

final class JdbcTraceRepositoryTestSupport {
    private JdbcTraceRepositoryTestSupport() {
    }

    static JdbcTraceRepository repository() {
        return new JdbcTraceRepository();
    }
}
