package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayAccessApplicationTest {
    @Test
    void localDefaultsExposeAllCoreEndpoints() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.main.web-application-type=none")) {
            assertEquals("jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1", context.getEnvironment().getProperty("spring.datasource.url"));
            assertEquals("localhost:9092", context.getEnvironment().getProperty("spring.kafka.bootstrap-servers"));
            assertEquals(false, context.getEnvironment().getProperty("gateway.command.dispatch.enabled", Boolean.class));
            assertEquals(9999, context.getEnvironment().getProperty("gateway.udp.port", Integer.class));
        }
    }
}
