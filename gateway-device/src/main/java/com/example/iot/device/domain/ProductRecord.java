package com.example.iot.device.domain;

public record ProductRecord(
    String productKey,
    String productName,
    boolean enabled
) {
}
