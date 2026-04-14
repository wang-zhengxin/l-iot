package com.example.iot.infra.session;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

final class RedisSessionRepositoryTestSupport {
    private static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:7")).withExposedPorts(6379);
    private static final LettuceConnectionFactory CONNECTION_FACTORY;
    private static final StringRedisTemplate REDIS_TEMPLATE;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    static {
        REDIS.start();
        CONNECTION_FACTORY = new LettuceConnectionFactory(REDIS.getHost(), REDIS.getMappedPort(6379));
        CONNECTION_FACTORY.afterPropertiesSet();
        REDIS_TEMPLATE = new StringRedisTemplate(CONNECTION_FACTORY);
        REDIS_TEMPLATE.afterPropertiesSet();
    }

    private RedisSessionRepositoryTestSupport() {
    }

    static RedisSessionRepository repository() {
        return new RedisSessionRepository(REDIS_TEMPLATE, OBJECT_MAPPER, Duration.ofMinutes(10));
    }

    static String rawValue(String deviceId) {
        return REDIS_TEMPLATE.opsForValue().get("gateway:session:" + deviceId);
    }
}
