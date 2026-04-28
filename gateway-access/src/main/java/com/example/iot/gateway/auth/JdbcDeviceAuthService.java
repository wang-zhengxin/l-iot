package com.example.iot.gateway.auth;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.service.DeviceAuthResult;
import com.example.iot.device.service.DeviceAuthService;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

public final class JdbcDeviceAuthService implements DeviceAuthService {
    private final JdbcTemplate jdbcTemplate;

    public JdbcDeviceAuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public DeviceAuthResult authenticate(DeviceCredentials credentials) {
        Optional<DeviceRecord> maybeRecord = jdbcTemplate.query(
            "SELECT product_key, device_id, device_secret, enabled, status FROM devices WHERE product_key = ? AND device_id = ?",
            (rs, rowNum) -> new DeviceRecord(
                rs.getString("product_key"),
                rs.getString("device_id"),
                rs.getString("device_secret"),
                rs.getBoolean("enabled"),
                DeviceStatus.valueOf(rs.getString("status"))
            ),
            credentials.productKey(),
            credentials.deviceId()
        ).stream().findFirst();
        if (maybeRecord.isEmpty()) {
            return DeviceAuthResult.failed("DEVICE_NOT_FOUND");
        }
        DeviceRecord record = maybeRecord.get();
        if (!record.enabled()) {
            return DeviceAuthResult.failed("DEVICE_DISABLED");
        }
        if (!record.deviceSecret().equals(credentials.deviceSecret())) {
            return DeviceAuthResult.failed("BAD_SECRET");
        }
        return DeviceAuthResult.success(record);
    }
}
