package com.example.iot.infra.event;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;

public final class KafkaGatewayEventPublisher implements GatewayEventPublisher {
    @Override
    public void publishUpstream(UnifiedMessage message) {
        // minimal stub for current task; Kafka wiring comes later
    }
}
