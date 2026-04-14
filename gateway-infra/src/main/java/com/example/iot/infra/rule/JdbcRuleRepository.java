package com.example.iot.infra.rule;

import com.example.iot.common.rule.RuleRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class JdbcRuleRepository {
    private final List<RuleRecord> rules = new CopyOnWriteArrayList<>();

    public void save(RuleRecord ruleRecord) {
        rules.add(ruleRecord);
    }

    public List<RuleRecord> findByProductKey(String productKey) {
        return rules.stream().filter(rule -> rule.productKey().equals(productKey)).toList();
    }
}
