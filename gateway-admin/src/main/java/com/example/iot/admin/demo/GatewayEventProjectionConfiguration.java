package com.example.iot.admin.demo;

import com.example.iot.common.message.UnifiedMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@ConditionalOnProperty(name = "gateway.events.projection.enabled", havingValue = "true")
public class GatewayEventProjectionConfiguration {
    @Bean
    GatewayEventProjectionService gatewayEventProjectionService(JdbcTemplate jdbcTemplate) {
        return new GatewayEventProjectionService(jdbcTemplate);
    }

    @Bean
    ConsumerFactory<String, UnifiedMessage> gatewayEventConsumerFactory(
        @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers
    ) {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "gateway-admin-projection");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        JsonDeserializer<UnifiedMessage> valueDeserializer = new JsonDeserializer<>(UnifiedMessage.class);
        valueDeserializer.addTrustedPackages("com.example.iot.common.message");
        valueDeserializer.ignoreTypeHeaders();
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), valueDeserializer);
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, UnifiedMessage> gatewayEventKafkaListenerContainerFactory(
        ConsumerFactory<String, UnifiedMessage> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, UnifiedMessage> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }

    @Bean
    GatewayEventProjector gatewayEventProjector(GatewayEventProjectionService projectionService) {
        return new GatewayEventProjector(projectionService);
    }

    static final class GatewayEventProjector {
        private final GatewayEventProjectionService projectionService;

        GatewayEventProjector(GatewayEventProjectionService projectionService) {
            this.projectionService = projectionService;
        }

        @KafkaListener(topics = "gateway.events", containerFactory = "gatewayEventKafkaListenerContainerFactory")
        public void project(UnifiedMessage message) {
            projectionService.project(message);
        }
    }
}
