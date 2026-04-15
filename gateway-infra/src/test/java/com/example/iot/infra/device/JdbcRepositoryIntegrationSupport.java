package com.example.iot.infra.device;

import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.rule.JdbcRuleRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JdbcRepositoryIntegrationSupport {
    private static final JdbcTemplate JDBC_TEMPLATE;

    static {
        try {
            DataSource dataSource = new DriverManagerDataSource("jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
            JDBC_TEMPLATE = new JdbcTemplate(dataSource);
            String schema = Files.readString(Path.of("src/main/resources/schema.sql"));
            for (String statement : schema.split(";")) {
                String sql = statement.trim();
                if (!sql.isEmpty()) {
                    JDBC_TEMPLATE.execute(sql);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("FAILED_TO_INIT_JDBC_TEST_SUPPORT", e);
        }
    }

    private JdbcRepositoryIntegrationSupport() {
    }

    public static JdbcDeviceRepository deviceRepository() {
        return new JdbcDeviceRepository(JDBC_TEMPLATE);
    }

    public static JdbcCommandRepository commandRepository() {
        return new JdbcCommandRepository(JDBC_TEMPLATE);
    }

    public static JdbcAlertRepository alertRepository() {
        return new JdbcAlertRepository(JDBC_TEMPLATE);
    }

    public static JdbcTraceRepository traceRepository() {
        return new JdbcTraceRepository(JDBC_TEMPLATE);
    }

    public static JdbcRuleRepository ruleRepository() {
        return new JdbcRuleRepository(JDBC_TEMPLATE);
    }
}
