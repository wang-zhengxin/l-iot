package com.example.iot.gateway.udp;

import com.example.iot.common.protocol.UdpPayloadEnvelope;

public final class UdpMessageTranslator {
    public UdpPayloadEnvelope translate(String payload) {
        String[] parts = payload.split(":", 3);
        return new UdpPayloadEnvelope(parts[0], parts[1], parts[2]);
    }
}
