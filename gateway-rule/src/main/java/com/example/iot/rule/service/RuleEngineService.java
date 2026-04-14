package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class RuleEngineService {
    private final List<RuleRecord> rules;

    public RuleEngineService(List<RuleRecord> rules) {
        this.rules = rules;
    }

    public RuleEvaluationResult evaluate(TraceRecord traceRecord) {
        return rules.stream()
            .filter(RuleRecord::enabled)
            .filter(rule -> rule.productKey().equals(traceRecord.productKey()))
            .filter(rule -> rule.matchValue().equals(traceRecord.eventCode()))
            .findFirst()
            .map(rule -> new RuleEvaluationResult(true, rule))
            .orElse(new RuleEvaluationResult(false, null));
    }
}
