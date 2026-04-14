package com.example.iot.infra.alert;

import com.example.iot.common.alert.AlertRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class JdbcAlertRepository {
    private final List<AlertRecord> alerts = new CopyOnWriteArrayList<>();

    public void save(AlertRecord alertRecord) {
        alerts.add(alertRecord);
    }

    public List<AlertRecord> findByDeviceId(String deviceId) {
        return alerts.stream().filter(alert -> alert.deviceId().equals(deviceId)).toList();
    }

    public List<AlertRecord> findAll() {
        return List.copyOf(alerts);
    }
}
