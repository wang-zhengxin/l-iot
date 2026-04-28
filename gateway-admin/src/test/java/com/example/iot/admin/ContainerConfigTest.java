package com.example.iot.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
        factory.setResources(new ClassPathResource("application-docker.yml"));
        Properties properties = factory.getObject();

        assertEquals("mysql", properties.getProperty("spring.datasource.host"));
        assertEquals("redis", properties.getProperty("spring.data.redis.host"));
        assertEquals("true", properties.getProperty("demo.probe.seed.enabled"));
    }

    @Test
    void dockerComposeUsesSingleBrokerSafeKafkaInternals() throws IOException {
        String compose = Files.readString(resolveComposeFile());

        assertTrue(compose.contains("KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092"));
        assertTrue(compose.contains("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1"));
        assertTrue(compose.contains("KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1"));
        assertTrue(compose.contains("KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1"));
    }

    private Path resolveComposeFile() {
        Path root = Path.of("docker-compose.local.yml");
        if (Files.exists(root)) {
            return root;
        }
        Path parent = Path.of("..", "docker-compose.local.yml");
        if (Files.exists(parent)) {
            return parent;
        }
        throw new IllegalStateException("docker-compose.local.yml not found");
    }
}
