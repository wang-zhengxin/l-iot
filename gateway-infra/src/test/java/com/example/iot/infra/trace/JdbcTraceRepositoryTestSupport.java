package com.example.iot.infra.trace;

import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;

final class JdbcTraceRepositoryTestSupport {
    private JdbcTraceRepositoryTestSupport() {
    }

    static JdbcTraceRepository repository() {
        return JdbcRepositoryIntegrationSupport.traceRepository();
    }
}
