package com.example.iot.infra.analytics;

public final class ClickHouseStatsRepository {
    private long onlineCount = 1;
    private long totalDevices = 1;
    private long openAlerts = 1;
    private long totalAlerts = 1;

    public long onlineCount() {
        return onlineCount;
    }

    public long totalDevices() {
        return totalDevices;
    }

    public long openAlerts() {
        return openAlerts;
    }

    public long totalAlerts() {
        return totalAlerts;
    }
}
