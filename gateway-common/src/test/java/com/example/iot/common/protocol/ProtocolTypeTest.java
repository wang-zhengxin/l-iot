package com.example.iot.common.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtocolTypeTest {
    @Test
    void exposesCanonicalProtocolNames() {
        assertEquals("WEBSOCKET_MQTT", ProtocolType.WEBSOCKET_MQTT.name());
        assertEquals("TCP_PRIVATE", ProtocolType.TCP_PRIVATE.name());
        assertEquals("UDP_PACKET", ProtocolType.UDP_PACKET.name());
    }
}
