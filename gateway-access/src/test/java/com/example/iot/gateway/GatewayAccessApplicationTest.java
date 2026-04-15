package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayAccessApplicationTest {
    @Test
    void protocolPortsAreExposedInConfiguration() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.main.web-application-type=none")) {
            assertEquals(8083, context.getEnvironment().getProperty("gateway.websocket.port", Integer.class));
            assertEquals(1884, context.getEnvironment().getProperty("gateway.tcp-private.port", Integer.class));
            assertEquals(9999, context.getEnvironment().getProperty("gateway.udp.port", Integer.class));
        }
    }
}
