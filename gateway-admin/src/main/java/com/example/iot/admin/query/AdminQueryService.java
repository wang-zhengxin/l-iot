package com.example.iot.admin.query;

import com.example.iot.common.query.AlertSummaryView;
import com.example.iot.common.query.AnalyticsSummaryView;
import com.example.iot.common.query.CommandSummaryView;
import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.common.query.TraceSummaryView;
import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.analytics.ClickHouseStatsRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.device.JdbcDeviceRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public final class AdminQueryService {
    private final JdbcDeviceRepository deviceRepository;
    private final JdbcCommandRepository commandRepository;
    private final JdbcAlertRepository alertRepository;
    private final JdbcTraceRepository traceRepository;
    private final ClickHouseStatsRepository statsRepository;

    public AdminQueryService(
        JdbcDeviceRepository deviceRepository,
        JdbcCommandRepository commandRepository,
        JdbcAlertRepository alertRepository,
        JdbcTraceRepository traceRepository,
        ClickHouseStatsRepository statsRepository
    ) {
        this.deviceRepository = deviceRepository;
        this.commandRepository = commandRepository;
        this.alertRepository = alertRepository;
        this.traceRepository = traceRepository;
        this.statsRepository = statsRepository;
    }

    public List<DeviceSummaryView> devices() {
        return deviceRepository.findAll().stream()
            .map(device -> new DeviceSummaryView(device.productKey(), device.deviceId(), device.status().name(), device.enabled()))
            .toList();
    }

    public List<CommandSummaryView> commands() {
        return commandRepository.findByDeviceId("dev-1").stream()
            .map(command -> new CommandSummaryView(command.commandId(), command.deviceId(), command.commandName(), command.status().name(), command.failureReason()))
            .toList();
    }

    public List<AlertSummaryView> alerts() {
        return alertRepository.findAll().stream()
            .map(alert -> new AlertSummaryView(alert.alertId(), alert.deviceId(), alert.alertCode(), alert.status().name(), alert.message()))
            .toList();
    }

    public List<TraceSummaryView> traces() {
        return traceRepository.findAll().stream()
            .map(trace -> new TraceSummaryView(trace.traceId(), trace.deviceId(), trace.eventType().name(), trace.eventCode()))
            .toList();
    }

    public AnalyticsSummaryView summary() {
        return new AnalyticsSummaryView(
            new com.example.iot.common.analytics.OnlineStatsView(statsRepository.onlineCount(), statsRepository.totalDevices()),
            new com.example.iot.common.analytics.AlertStatsView(statsRepository.openAlerts(), statsRepository.totalAlerts())
        );
    }
}
