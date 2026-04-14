package com.example.iot.admin.query;

import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.infra.device.JdbcDeviceRepository;

import java.util.List;

public final class AdminQueryService {
    private final JdbcDeviceRepository deviceRepository;

    public AdminQueryService(JdbcDeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public List<DeviceSummaryView> devices() {
        return deviceRepository.findAll().stream()
            .map(device -> new DeviceSummaryView(device.productKey(), device.deviceId(), device.status().name(), device.enabled()))
            .toList();
    }
}
