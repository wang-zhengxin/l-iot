package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.profiles.active=docker", "--spring.main.web-application-type=none")) {
            assertEquals("mysql", context.getEnvironment().getProperty("spring.datasource.host"));
            assertEquals("kafka:9092", context.getEnvironment().getProperty("spring.kafka.bootstrap-servers"));
        }
    }
}
