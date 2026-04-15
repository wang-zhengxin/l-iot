package com.example.iot.analytics.service;

import com.example.iot.infra.analytics.ClickHouseStatsRepository;

final class AnalyticsQueryServiceTestSupport {
    private AnalyticsQueryServiceTestSupport() {
    }

    static AnalyticsQueryService service() {
        return new AnalyticsQueryService(new ClickHouseStatsRepository());
    }
}
