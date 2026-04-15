package com.example.iot.infra.device;

final class JdbcDeviceRepositoryTestSupport {
    private JdbcDeviceRepositoryTestSupport() {
    }

    static JdbcDeviceRepository repository() {
        return JdbcRepositoryIntegrationSupport.deviceRepository();
    }
}
