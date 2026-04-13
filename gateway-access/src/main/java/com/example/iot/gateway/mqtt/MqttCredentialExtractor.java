package com.example.iot.gateway.mqtt;

import com.example.iot.common.auth.DeviceCredentials;
import io.netty.handler.codec.mqtt.MqttConnectMessage;

import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;

final class MqttCredentialExtractor {
    private MqttCredentialExtractor() {
    }

    static DeviceCredentials from(MqttConnectMessage message, SocketAddress remoteAddress) {
        String username = message.payload().userName();
        String[] parts = username.split(":", 2);
        String productKey = parts[0];
        String deviceId = parts[1];
        String secret = new String(message.payload().passwordInBytes(), StandardCharsets.UTF_8);
        return new DeviceCredentials(productKey, deviceId, secret, message.payload().clientIdentifier(), String.valueOf(remoteAddress));
    }
}
