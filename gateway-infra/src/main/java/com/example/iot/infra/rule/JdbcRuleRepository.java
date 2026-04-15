package com.example.iot.infra.rule;

import com.example.iot.common.rule.RuleRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public final class JdbcRuleRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcRuleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(RuleRecord ruleRecord) {
        jdbcTemplate.update(
            "MERGE INTO rules (rule_id, product_key, rule_type, match_value, enabled) KEY(rule_id) VALUES (?, ?, ?, ?, ?)",
            ruleRecord.ruleId(), ruleRecord.productKey(), ruleRecord.ruleType().name(), ruleRecord.matchValue(), ruleRecord.enabled()
        );
    }

    public List<RuleRecord> findByProductKey(String productKey) {
        return jdbcTemplate.query(
            "SELECT rule_id, product_key, rule_type, match_value, enabled FROM rules WHERE product_key = ?",
            (rs, rowNum) -> new RuleRecord(
                rs.getString("rule_id"),
                rs.getString("product_key"),
                com.example.iot.common.rule.RuleType.valueOf(rs.getString("rule_type")),
                rs.getString("match_value"),
                rs.getBoolean("enabled")
            ),
            productKey
        );
    }
}
