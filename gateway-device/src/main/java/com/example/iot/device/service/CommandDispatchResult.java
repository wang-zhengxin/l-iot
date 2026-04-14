package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;

public record CommandDispatchResult(CommandRecord record, boolean dispatched) {
}
