package com.example.iot.common.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceSummaryViewTest {
    @Test
    void createsDeviceSummaryView() {
        DeviceSummaryView view = new DeviceSummaryView("PK-1", "dev-1", "CREATED", true);

        assertEquals("dev-1", view.deviceId());
        assertEquals("CREATED", view.status());
    }
}
