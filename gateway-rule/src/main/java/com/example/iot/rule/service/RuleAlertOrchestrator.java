package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceRecord;

public final class RuleAlertOrchestrator {
    private final TraceService traceService;
    private final RuleEngineService ruleEngineService;
    private final AlertService alertService;

    public RuleAlertOrchestrator(TraceService traceService, RuleEngineService ruleEngineService, AlertService alertService) {
        this.traceService = traceService;
        this.ruleEngineService = ruleEngineService;
        this.alertService = alertService;
    }

    public void handle(TraceRecord traceRecord) {
        traceService.record(traceRecord);
        RuleEvaluationResult result = ruleEngineService.evaluate(traceRecord);
        if (result.matched()) {
            alertService.open(result.ruleRecord(), traceRecord);
        }
    }
}
