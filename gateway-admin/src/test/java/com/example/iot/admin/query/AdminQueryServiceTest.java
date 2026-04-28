package com.example.iot.admin.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminQueryServiceTest {
    @Test
    void filtersDevicesByStatus() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(1, service.devices("CREATED").size());
        assertEquals(0, service.devices("DISABLED").size());
    }

    @Test
    void returnsCommandsFromRepositoryData() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(1, service.commands().size());
        assertEquals("dev-1", service.commands().get(0).deviceId());
    }

    @Test
    void summaryReflectsRepositoryData() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(0, service.summary().onlineStats().onlineCount());
        assertEquals(1, service.summary().onlineStats().totalDevices());
        assertEquals(1, service.summary().alertStats().openAlerts());
        assertEquals(1, service.summary().alertStats().totalAlerts());
    }
}
