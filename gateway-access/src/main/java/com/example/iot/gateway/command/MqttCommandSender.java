package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.session.DeviceSession;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.handler.codec.mqtt.MqttFixedHeader;
import io.netty.handler.codec.mqtt.MqttMessageType;
import io.netty.handler.codec.mqtt.MqttPublishMessage;
import io.netty.handler.codec.mqtt.MqttPublishVariableHeader;
import io.netty.handler.codec.mqtt.MqttQoS;

import java.util.Map;

public final class MqttCommandSender implements CommandSender {
    private final DeviceChannelRegistry channelRegistry;
    private final ObjectMapper objectMapper;

    public MqttCommandSender(DeviceChannelRegistry channelRegistry, ObjectMapper objectMapper) {
        this.channelRegistry = channelRegistry;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean send(DeviceSession session, CommandRecord commandRecord) {
        return channelRegistry.findByDeviceId(session.deviceId())
            .filter(Channel::isActive)
            .map(channel -> {
                channel.writeAndFlush(commandMessage(commandRecord));
                return true;
            })
            .orElse(false);
    }

    private MqttPublishMessage commandMessage(CommandRecord commandRecord) {
        try {
            return new MqttPublishMessage(
                new MqttFixedHeader(MqttMessageType.PUBLISH, false, MqttQoS.AT_MOST_ONCE, false, 0),
                new MqttPublishVariableHeader(commandTopic(commandRecord), 1),
                Unpooled.copiedBuffer(objectMapper.writeValueAsBytes(Map.of(
                    "commandId", commandRecord.commandId(),
                    "commandName", commandRecord.commandName(),
                    "payload", commandRecord.payload()
                )))
            );
        } catch (Exception e) {
            throw new IllegalStateException("COMMAND_SERIALIZATION_FAILED", e);
        }
    }

    private String commandTopic(CommandRecord commandRecord) {
        return "/sys/" + commandRecord.productKey() + "/" + commandRecord.deviceId() + "/command/request";
    }
}
