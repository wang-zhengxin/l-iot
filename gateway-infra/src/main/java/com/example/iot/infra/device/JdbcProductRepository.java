package com.example.iot.infra.device;

import com.example.iot.device.domain.ProductRecord;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class JdbcProductRepository {
    private final Map<String, ProductRecord> store = new ConcurrentHashMap<>();

    public void save(ProductRecord record) {
        store.put(record.productKey(), record);
    }

    public Optional<ProductRecord> find(String productKey) {
        return Optional.ofNullable(store.get(productKey));
    }
}
