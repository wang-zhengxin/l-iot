package com.example.iot.infra.config;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.analytics.ClickHouseStatsRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.command.KafkaCommandEventPublisher;
import com.example.iot.infra.device.JdbcDeviceRepository;
import com.example.iot.infra.device.JdbcProductRepository;
import com.example.iot.infra.event.KafkaGatewayEventPublisher;
import com.example.iot.infra.rule.JdbcRuleRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.kafka.core.KafkaTemplate;

import javax.sql.DataSource;

@Configuration
public class InfraConfiguration {
    @Bean
    DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Bean
    JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    JdbcProductRepository jdbcProductRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcProductRepository(jdbcTemplate);
    }

    @Bean
    JdbcDeviceRepository jdbcDeviceRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcDeviceRepository(jdbcTemplate);
    }

    @Bean
    JdbcCommandRepository jdbcCommandRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcCommandRepository(jdbcTemplate);
    }

    @Bean
    JdbcTraceRepository jdbcTraceRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcTraceRepository(jdbcTemplate);
    }

    @Bean
    JdbcAlertRepository jdbcAlertRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcAlertRepository(jdbcTemplate);
    }

    @Bean
    JdbcRuleRepository jdbcRuleRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRuleRepository(jdbcTemplate);
    }

    @Bean
    ClickHouseStatsRepository clickHouseStatsRepository() {
        return new ClickHouseStatsRepository();
    }

    @Bean
    GatewayEventPublisher gatewayEventPublisher(KafkaTemplate<String, UnifiedMessage> kafkaTemplate) {
        return new KafkaGatewayEventPublisher(kafkaTemplate, "gateway.events");
    }

    @Bean
    KafkaCommandEventPublisher kafkaCommandEventPublisher(KafkaTemplate<String, CommandRecord> kafkaTemplate) {
        return new KafkaCommandEventPublisher(kafkaTemplate, "command.events");
    }
}
