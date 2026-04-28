package com.example.iot.gateway.command;

import com.example.iot.common.session.DeviceSession;
import io.netty.channel.Channel;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class DeviceChannelRegistry {
    private final ConcurrentMap<String, Channel> channels = new ConcurrentHashMap<>();

    public void register(DeviceSession session, Channel channel) {
        channels.put(session.deviceId(), channel);
    }

    public Optional<Channel> findByDeviceId(String deviceId) {
        return Optional.ofNullable(channels.get(deviceId));
    }

    public void unregister(DeviceSession session, Channel channel) {
        channels.remove(session.deviceId(), channel);
    }
}
