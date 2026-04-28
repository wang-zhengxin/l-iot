package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class GatewayRuntimeConfigurationTest {
    @Test
    void contextProvidesMqttRuntimeBootstrap() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.main.web-application-type=none")) {
            assertNotNull(context.getBean("mqttGatewayRuntime"));
        }
    }
}
