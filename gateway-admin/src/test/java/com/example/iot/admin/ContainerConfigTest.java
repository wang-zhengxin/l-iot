package com.example.iot.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAdminApplication.class, "--spring.profiles.active=docker", "--spring.main.web-application-type=none")) {
            assertEquals("mysql", context.getEnvironment().getProperty("spring.datasource.host"));
            assertEquals("redis", context.getEnvironment().getProperty("spring.data.redis.host"));
        }
    }
}
