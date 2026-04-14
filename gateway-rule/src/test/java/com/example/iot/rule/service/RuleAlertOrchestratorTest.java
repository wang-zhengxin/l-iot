package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RuleAlertOrchestratorTest {
    @Test
    void matchedTraceCreatesAlertAndStoresTrace() {
        TraceService traceService = new TraceService(new ArrayList<>());
        RuleEngineService ruleEngineService = new RuleEngineService(List.of(new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true)));
        AlertService alertService = new AlertService(new ArrayList<>());
        RuleAlertOrchestrator orchestrator = new RuleAlertOrchestrator(traceService, ruleEngineService, alertService);

        orchestrator.handle(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now()));

        assertEquals(1, traceService.history("dev-1").size());
        assertEquals(1, alertService.history("dev-1").size());
    }
}
