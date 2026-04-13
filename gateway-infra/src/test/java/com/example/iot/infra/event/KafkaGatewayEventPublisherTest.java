package com.example.iot.infra.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class KafkaGatewayEventPublisherTest {
    @Test
    void publisherCanBeConstructed() {
        assertDoesNotThrow(KafkaGatewayEventPublisher::new);
    }
}
