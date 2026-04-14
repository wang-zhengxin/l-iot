package com.example.iot.common.command;

public enum CommandStatus {
    PENDING,
    SENT,
    ACKED,
    SUCCEEDED,
    FAILED,
    TIMEOUT
}
