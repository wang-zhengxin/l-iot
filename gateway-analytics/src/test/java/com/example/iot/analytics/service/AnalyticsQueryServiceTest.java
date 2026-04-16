package com.example.iot.analytics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsQueryServiceTest {
    @Test
    void summaryContainsNonNegativeCounts() {
        AnalyticsQueryService service = AnalyticsQueryServiceTestSupport.service();

        assertTrue(service.summary().onlineStats().onlineCount() >= 0);
        assertTrue(service.summary().alertStats().totalAlerts() >= 0);
    }
}
