package com.example.iot.admin.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminQueryServiceTest {
    @Test
    void returnsAlertsAndTracesAlongsideDevices() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(1, service.alerts().size());
        assertEquals(1, service.traces().size());
        assertTrue(service.summary().onlineStats().onlineCount() >= 0);
    }
}
