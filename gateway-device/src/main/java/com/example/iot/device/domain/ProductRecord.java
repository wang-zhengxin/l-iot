package com.example.iot.device.domain;

import com.example.iot.common.device.ProductStatus;

public record ProductRecord(
    String productKey,
    String productName,
    ProductStatus status
) {
}
