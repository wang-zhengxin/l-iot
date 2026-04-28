package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.session.DeviceSession;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MqttCommandSenderTest {
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void sendsCommandPublishToRegisteredDeviceChannel() throws Exception {
        DeviceChannelRegistry channelRegistry = new DeviceChannelRegistry();
        EmbeddedChannel channel = new EmbeddedChannel();
        DeviceSession session = session();
        channelRegistry.register(session, channel);
        MqttCommandSender sender = new MqttCommandSender(channelRegistry, objectMapper);

        boolean sent = sender.send(session, commandRecord());

        assertTrue(sent);
        MqttPublishMessage publishMessage = channel.readOutbound();
        assertEquals("/sys/PK-1/dev-1/command/request", publishMessage.variableHeader().topicName());
        Map<String, Object> payload = objectMapper.readValue(
            publishMessage.payload().toString(StandardCharsets.UTF_8),
            new TypeReference<>() { }
        );
        assertEquals("cmd-1", payload.get("commandId"));
        assertEquals("REBOOT", payload.get("commandName"));
        assertEquals(Map.of("mode", "safe"), payload.get("payload"));
    }

    @Test
    void returnsFalseWhenDeviceChannelIsMissing() {
        MqttCommandSender sender = new MqttCommandSender(new DeviceChannelRegistry(), objectMapper);

        boolean sent = sender.send(session(), commandRecord());

        assertFalse(sent);
    }

    private static DeviceSession session() {
        return new DeviceSession("dev-1", "PK-1", "session-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);
    }

    private static CommandRecord commandRecord() {
        return new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "REBOOT", Map.of("mode", "safe"), CommandStatus.PENDING, Instant.now(), null, null, null);
    }
}
