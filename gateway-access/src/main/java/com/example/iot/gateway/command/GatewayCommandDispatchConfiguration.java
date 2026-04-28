package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@ConditionalOnProperty(name = "gateway.command.dispatch.enabled", havingValue = "true")
public class GatewayCommandDispatchConfiguration {
    @Bean
    JdbcCommandStateRepository jdbcCommandStateRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcCommandStateRepository(jdbcTemplate);
    }

    @Bean
    CommandSender commandSender(DeviceChannelRegistry deviceChannelRegistry, ObjectMapper objectMapper) {
        return new MqttCommandSender(deviceChannelRegistry, objectMapper);
    }

    @Bean
    GatewayCommandRouter gatewayCommandRouter(com.example.iot.gateway.session.SessionRepository sessionRepository, CommandSender commandSender) {
        return new GatewayCommandRouter(sessionRepository, commandSender);
    }

    @Bean
    GatewayCommandDispatchService gatewayCommandDispatchService(
        JdbcCommandStateRepository jdbcCommandStateRepository,
        GatewayCommandRouter gatewayCommandRouter
    ) {
        return new GatewayCommandDispatchService(jdbcCommandStateRepository, gatewayCommandRouter);
    }

    @Bean
    ConsumerFactory<String, CommandRecord> commandEventConsumerFactory(
        @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers
    ) {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "gateway-access-command-dispatch");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        JsonDeserializer<CommandRecord> valueDeserializer = new JsonDeserializer<>(CommandRecord.class);
        valueDeserializer.addTrustedPackages("com.example.iot.common.command");
        valueDeserializer.ignoreTypeHeaders();
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), valueDeserializer);
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, CommandRecord> commandEventKafkaListenerContainerFactory(
        ConsumerFactory<String, CommandRecord> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, CommandRecord> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }

    @Bean
    GatewayCommandDispatchListener gatewayCommandDispatchListener(GatewayCommandDispatchService gatewayCommandDispatchService) {
        return new GatewayCommandDispatchListener(gatewayCommandDispatchService);
    }

    static final class GatewayCommandDispatchListener {
        private final GatewayCommandDispatchService gatewayCommandDispatchService;

        GatewayCommandDispatchListener(GatewayCommandDispatchService gatewayCommandDispatchService) {
            this.gatewayCommandDispatchService = gatewayCommandDispatchService;
        }

        @KafkaListener(topics = "command.events", containerFactory = "commandEventKafkaListenerContainerFactory")
        public void dispatch(CommandRecord commandRecord) {
            gatewayCommandDispatchService.dispatch(commandRecord);
        }
    }
}
