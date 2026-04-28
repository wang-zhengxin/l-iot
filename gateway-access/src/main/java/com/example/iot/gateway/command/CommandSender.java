package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.session.DeviceSession;

public interface CommandSender {
    boolean send(DeviceSession session, CommandRecord commandRecord);
}
