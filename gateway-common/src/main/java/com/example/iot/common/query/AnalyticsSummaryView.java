package com.example.iot.common.query;

import com.example.iot.common.analytics.AlertStatsView;
import com.example.iot.common.analytics.OnlineStatsView;

public record AnalyticsSummaryView(
    OnlineStatsView onlineStats,
    AlertStatsView alertStats
) {
}
