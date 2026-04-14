package com.example.iot.rule.service;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.trace.TraceRecord;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class AlertService {
    private final List<AlertRecord> alerts;

    public AlertService(List<AlertRecord> alerts) {
        this.alerts = alerts;
    }

    public AlertRecord open(RuleRecord rule, TraceRecord traceRecord) {
        AlertRecord alert = new AlertRecord(
            UUID.randomUUID().toString(),
            rule.ruleId(),
            traceRecord.productKey(),
            traceRecord.deviceId(),
            traceRecord.eventCode(),
            AlertStatus.OPEN,
            "Matched rule " + rule.ruleId(),
            Instant.now()
        );
        alerts.add(alert);
        return alert;
    }

    public List<AlertRecord> history(String deviceId) {
        return alerts.stream().filter(alert -> alert.deviceId().equals(deviceId)).toList();
    }
}
