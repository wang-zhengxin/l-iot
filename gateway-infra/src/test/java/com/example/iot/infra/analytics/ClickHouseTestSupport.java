package com.example.iot.infra.analytics;

final class ClickHouseTestSupport {
    private ClickHouseTestSupport() {
    }

    static ClickHouseTraceFactRepository traceRepository() {
        return new ClickHouseTraceFactRepository();
    }

    static ClickHouseAlertFactRepository alertRepository() {
        return new ClickHouseAlertFactRepository();
    }

    static ClickHouseCommandFactRepository commandRepository() {
        return new ClickHouseCommandFactRepository();
    }
}
