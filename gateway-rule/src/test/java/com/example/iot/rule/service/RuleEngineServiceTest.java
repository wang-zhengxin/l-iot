package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleEngineServiceTest {
    @Test
    void matchesOfflineRuleAgainstOfflineStatusEvent() {
        RuleEngineService service = new RuleEngineService(List.of(new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true)));

        RuleEvaluationResult result = service.evaluate(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now()));

        assertTrue(result.matched());
    }
}
