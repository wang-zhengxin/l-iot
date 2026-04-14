package com.example.iot.admin.query;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.infra.device.JdbcDeviceRepository;

final class AdminQueryServiceTestSupport {
    private AdminQueryServiceTestSupport() {
    }

    static AdminQueryService service() {
        JdbcDeviceRepository repository = new JdbcDeviceRepository();
        repository.save(new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED));
        return new AdminQueryService(repository);
    }
}
