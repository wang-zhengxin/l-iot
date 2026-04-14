package com.example.iot.rule.service;

import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlertServiceTest {
    @Test
    void createsOpenAlertFromMatchedRule() {
        AlertService service = new AlertService(new ArrayList<>());
        RuleRecord rule = new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true);
        TraceRecord trace = new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now());

        var alert = service.open(rule, trace);

        assertEquals(AlertStatus.OPEN, alert.status());
        assertEquals("dev-1", alert.deviceId());
    }
}
