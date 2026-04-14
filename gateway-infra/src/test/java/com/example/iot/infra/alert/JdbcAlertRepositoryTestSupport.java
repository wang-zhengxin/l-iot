package com.example.iot.infra.alert;

final class JdbcAlertRepositoryTestSupport {
    private JdbcAlertRepositoryTestSupport() {
    }

    static JdbcAlertRepository repository() {
        return new JdbcAlertRepository();
    }
}
