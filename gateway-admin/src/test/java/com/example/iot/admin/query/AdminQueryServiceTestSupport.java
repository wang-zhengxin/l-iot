package com.example.iot.admin.query;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.infra.alert.JdbcAlertRepository;
import com.example.iot.infra.command.JdbcCommandRepository;
import com.example.iot.infra.device.JdbcDeviceRepository;
import com.example.iot.infra.trace.JdbcTraceRepository;

import java.time.Instant;
import java.util.Map;

final class AdminQueryServiceTestSupport {
    private AdminQueryServiceTestSupport() {
    }

    static AdminQueryService service() {
        JdbcDeviceRepository deviceRepository = new JdbcDeviceRepository();
        deviceRepository.save(new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED));

        JdbcCommandRepository commandRepository = new JdbcCommandRepository();
        JdbcAlertRepository alertRepository = new JdbcAlertRepository();
        alertRepository.save(new AlertRecord("alert-1", "rule-1", "PK-1", "dev-1", "OFFLINE", AlertStatus.OPEN, "Matched rule", Instant.now()));

        JdbcTraceRepository traceRepository = new JdbcTraceRepository();
        traceRepository.save(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        return new AdminQueryService(deviceRepository, commandRepository, alertRepository, traceRepository);
    }
}
