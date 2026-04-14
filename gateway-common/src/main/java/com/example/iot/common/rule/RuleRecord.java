package com.example.iot.common.rule;

public record RuleRecord(
    String ruleId,
    String productKey,
    RuleType ruleType,
    String matchValue,
    boolean enabled
) {
}
