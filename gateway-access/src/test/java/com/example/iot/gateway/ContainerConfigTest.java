package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
        factory.setResources(new ClassPathResource("application-docker.yml"));
        Properties properties = factory.getObject();

        assertEquals("mysql", properties.getProperty("spring.datasource.host"));
        assertEquals("kafka:9092", properties.getProperty("spring.kafka.bootstrap-servers"));
        assertEquals("true", properties.getProperty("gateway.command.dispatch.enabled"));
    }
}
