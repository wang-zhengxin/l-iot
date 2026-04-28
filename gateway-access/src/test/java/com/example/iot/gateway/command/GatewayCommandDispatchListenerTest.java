package com.example.iot.gateway.command;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.annotation.KafkaListener;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GatewayCommandDispatchListenerTest {
    @Test
    void listenerMethodIsBoundToCommandEventsTopic() throws Exception {
        Method dispatch = GatewayCommandDispatchConfiguration.GatewayCommandDispatchListener.class
            .getDeclaredMethod("dispatch", com.example.iot.common.command.CommandRecord.class);

        KafkaListener kafkaListener = dispatch.getAnnotation(KafkaListener.class);

        assertNotNull(kafkaListener);
        assertArrayEquals(new String[]{"command.events"}, kafkaListener.topics());
    }
}
