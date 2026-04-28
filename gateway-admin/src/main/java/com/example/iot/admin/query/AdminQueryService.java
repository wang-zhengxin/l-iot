package com.example.iot.admin.query;

import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.query.AlertSummaryView;
import com.example.iot.common.query.AnalyticsSummaryView;
import com.example.iot.common.query.CommandSummaryView;
import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.common.query.TraceSummaryView;
import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.device.JdbcDeviceRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public final class AdminQueryService {
    private final JdbcDeviceRepository deviceRepository;
    private final JdbcCommandRepository commandRepository;
    private final JdbcAlertRepository alertRepository;
    private final JdbcTraceRepository traceRepository;
    private final JdbcTemplate jdbcTemplate;

    public AdminQueryService(
        JdbcDeviceRepository deviceRepository,
        JdbcCommandRepository commandRepository,
        JdbcAlertRepository alertRepository,
        JdbcTraceRepository traceRepository,
        JdbcTemplate jdbcTemplate
    ) {
        this.deviceRepository = deviceRepository;
        this.commandRepository = commandRepository;
        this.alertRepository = alertRepository;
        this.traceRepository = traceRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<DeviceSummaryView> devices() {
        return devices(null);
    }

    public List<DeviceSummaryView> devices(String status) {
        return deviceRepository.findAll().stream()
            .map(device -> new DeviceSummaryView(device.productKey(), device.deviceId(), device.status().name(), device.enabled()))
            .filter(view -> status == null || view.status().equals(status))
            .toList();
    }

    public List<CommandSummaryView> commands() {
        return jdbcTemplate.query(
            "SELECT command_id, device_id, command_name, status, failure_reason FROM commands ORDER BY command_id",
            (rs, rowNum) -> new CommandSummaryView(
                rs.getString("command_id"),
                rs.getString("device_id"),
                rs.getString("command_name"),
                rs.getString("status"),
                rs.getString("failure_reason")
            )
        );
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
        List<DeviceSummaryView> devices = devices();
        List<AlertSummaryView> alerts = alerts();
        return new AnalyticsSummaryView(
            new com.example.iot.common.analytics.OnlineStatsView(
                devices.stream().filter(device -> device.status().equals(DeviceStatus.ONLINE.name())).count(),
                devices.size()
            ),
            new com.example.iot.common.analytics.AlertStatsView(
                alerts.stream().filter(alert -> alert.status().equals(AlertStatus.OPEN.name())).count(),
                alerts.size()
            )
        );
    }
}
