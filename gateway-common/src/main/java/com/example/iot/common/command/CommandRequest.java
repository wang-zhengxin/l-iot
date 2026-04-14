package com.example.iot.common.command;

import java.util.Map;

public record CommandRequest(
    String productKey,
    String deviceId,
    String commandName,
    Map<String, Object> payload
) {
}
