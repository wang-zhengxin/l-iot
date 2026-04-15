package com.example.iot.infra.device;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JdbcDeviceRepositoryTest {
    @Test
    void repositoryUsesJdbcSupport() {
        JdbcDeviceRepository repository = JdbcRepositoryIntegrationSupport.deviceRepository();
        assertNotNull(repository);
    }

    @Test
    void savesAndFindsDeviceByCompositeKey() {
        JdbcDeviceRepository repository = JdbcRepositoryIntegrationSupport.deviceRepository();
        DeviceRecord record = new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED);

        repository.save(record);

        assertEquals("dev-1", repository.find("PK-1", "dev-1").orElseThrow().deviceId());
    }
}
