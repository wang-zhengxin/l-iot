package com.example.iot.analytics.service;

import com.example.iot.common.analytics.AlertStatsView;
import com.example.iot.common.analytics.OnlineStatsView;
import com.example.iot.common.query.AnalyticsSummaryView;
import com.example.iot.infra.analytics.ClickHouseStatsRepository;

public final class AnalyticsQueryService {
    private final ClickHouseStatsRepository statsRepository;

    public AnalyticsQueryService(ClickHouseStatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    public AnalyticsSummaryView summary() {
        return new AnalyticsSummaryView(
            new OnlineStatsView(statsRepository.onlineCount(), statsRepository.totalDevices()),
            new AlertStatsView(statsRepository.openAlerts(), statsRepository.totalAlerts())
        );
    }
}
