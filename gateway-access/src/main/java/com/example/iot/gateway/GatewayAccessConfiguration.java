package com.example.iot.gateway;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.device.service.DeviceAuthService;
import com.example.iot.gateway.auth.JdbcDeviceAuthService;
import com.example.iot.gateway.command.DeviceChannelRegistry;
import com.example.iot.gateway.mqtt.MqttConnectHandler;
import com.example.iot.gateway.mqtt.MqttGatewayInitializer;
import com.example.iot.gateway.mqtt.MqttPublishHandler;
import com.example.iot.gateway.mqtt.MqttSubscribeHandler;
import com.example.iot.gateway.mqtt.MqttTopicTranslator;
import com.example.iot.gateway.session.GatewaySessionService;
import com.example.iot.gateway.session.SessionConflictPolicy;
import com.example.iot.gateway.session.SessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import javax.sql.DataSource;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Configuration
public class GatewayAccessConfiguration {
    @Bean
    DataSource dataSource(
        @Value("${spring.datasource.url}") String url,
        @Value("${spring.datasource.username}") String username,
        @Value("${spring.datasource.password:}") String password,
        @Value("${spring.datasource.driver-class-name:}") String driverClassName
    ) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        if (!driverClassName.isBlank()) {
            dataSource.setDriverClassName(driverClassName);
        }
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    @Bean
    JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    LettuceConnectionFactory redisConnectionFactory(
        @Value("${spring.data.redis.host}") String host,
        @Value("${spring.data.redis.port}") int port
    ) {
        return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port));
    }

    @Bean
    StringRedisTemplate stringRedisTemplate(LettuceConnectionFactory redisConnectionFactory) {
        return new StringRedisTemplate(redisConnectionFactory);
    }

    @Bean
    SessionRepository sessionRepository(
        StringRedisTemplate redisTemplate,
        ObjectMapper objectMapper,
        @Value("${gateway.session.ttl-seconds:300}") long ttlSeconds
    ) {
        return new RedisBackedSessionRepository(redisTemplate, objectMapper, Duration.ofSeconds(ttlSeconds));
    }

    @Bean
    ProducerFactory<String, UnifiedMessage> unifiedMessageProducerFactory(
        @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers
    ) {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    KafkaTemplate<String, UnifiedMessage> kafkaTemplate(ProducerFactory<String, UnifiedMessage> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    GatewayEventPublisher gatewayEventPublisher(KafkaTemplate<String, UnifiedMessage> kafkaTemplate) {
        return message -> kafkaTemplate.send("gateway.events", message.deviceId(), message);
    }

    @Bean
    DeviceAuthService deviceAuthService(JdbcTemplate jdbcTemplate) {
        return new JdbcDeviceAuthService(jdbcTemplate);
    }

    @Bean
    GatewaySessionService gatewaySessionService(SessionRepository sessionRepository, GatewayEventPublisher gatewayEventPublisher) {
        return new GatewaySessionService(sessionRepository, SessionConflictPolicy.REPLACE_OLD, gatewayEventPublisher);
    }

    @Bean
    MqttTopicTranslator mqttTopicTranslator() {
        return new MqttTopicTranslator();
    }

    @Bean
    DeviceChannelRegistry deviceChannelRegistry() {
        return new DeviceChannelRegistry();
    }

    @Bean
    MqttConnectHandler mqttConnectHandler(
        DeviceAuthService deviceAuthService,
        GatewaySessionService gatewaySessionService,
        DeviceChannelRegistry deviceChannelRegistry,
        @Value("${gateway.node-id}") String nodeId
    ) {
        return new MqttConnectHandler(deviceAuthService, gatewaySessionService, deviceChannelRegistry, nodeId);
    }

    @Bean
    MqttPublishHandler mqttPublishHandler(MqttTopicTranslator mqttTopicTranslator, GatewayEventPublisher gatewayEventPublisher) {
        return new MqttPublishHandler(mqttTopicTranslator, gatewayEventPublisher);
    }

    @Bean
    MqttSubscribeHandler mqttSubscribeHandler() {
        return new MqttSubscribeHandler();
    }

    @Bean
    MqttGatewayInitializer mqttGatewayInitializer(
        MqttConnectHandler mqttConnectHandler,
        MqttPublishHandler mqttPublishHandler,
        MqttSubscribeHandler mqttSubscribeHandler
    ) {
        return new MqttGatewayInitializer(mqttConnectHandler, mqttPublishHandler, mqttSubscribeHandler);
    }

    private static final class RedisBackedSessionRepository implements SessionRepository {
        private final StringRedisTemplate redisTemplate;
        private final ObjectMapper objectMapper;
        private final Duration ttl;

        private RedisBackedSessionRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, Duration ttl) {
            this.redisTemplate = redisTemplate;
            this.objectMapper = objectMapper;
            this.ttl = ttl;
        }

        @Override
        public Optional<com.example.iot.common.session.DeviceSession> findByDeviceId(String deviceId) {
            String json = redisTemplate.opsForValue().get(key(deviceId));
            if (json == null) {
                return Optional.empty();
            }
            try {
                return Optional.of(objectMapper.readValue(json, com.example.iot.common.session.DeviceSession.class));
            } catch (Exception e) {
                throw new IllegalStateException("SESSION_DESERIALIZATION_FAILED", e);
            }
        }

        @Override
        public void save(com.example.iot.common.session.DeviceSession session) {
            try {
                redisTemplate.opsForValue().set(key(session.deviceId()), objectMapper.writeValueAsString(session), ttl);
            } catch (Exception e) {
                throw new IllegalStateException("SESSION_SERIALIZATION_FAILED", e);
            }
        }

        @Override
        public void deleteByDeviceId(String deviceId) {
            redisTemplate.delete(key(deviceId));
        }

        private String key(String deviceId) {
            return "gateway:session:" + deviceId;
        }
    }
}
