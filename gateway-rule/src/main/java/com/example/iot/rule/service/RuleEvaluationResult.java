package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;

public record RuleEvaluationResult(boolean matched, RuleRecord ruleRecord) {
}
