package com.example.iot.common.event;

import com.example.iot.common.message.UnifiedMessage;

public interface GatewayEventPublisher {
    void publishUpstream(UnifiedMessage message);
}
