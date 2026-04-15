package com.example.iot.analytics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyticsQueryServiceTest {
    @Test
    void returnsOnlineAndAlertCounts() {
        AnalyticsQueryService service = AnalyticsQueryServiceTestSupport.service();

        assertEquals(1, service.summary().onlineStats().onlineCount());
        assertEquals(1, service.summary().alertStats().openAlerts());
    }
}
