package com.example.iot.infra.alert;

import com.example.iot.infra.device.JdbcRepositoryIntegrationSupport;

final class JdbcAlertRepositoryTestSupport {
    private JdbcAlertRepositoryTestSupport() {
    }

    static JdbcAlertRepository repository() {
        return JdbcRepositoryIntegrationSupport.alertRepository();
    }
}
