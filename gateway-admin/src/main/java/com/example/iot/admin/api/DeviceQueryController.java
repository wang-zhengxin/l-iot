package com.example.iot.admin.api;

import com.example.iot.admin.query.AdminQueryService;
import com.example.iot.common.query.AlertSummaryView;
import com.example.iot.common.query.AnalyticsSummaryView;
import com.example.iot.common.query.CommandSummaryView;
import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.common.query.TraceSummaryView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class DeviceQueryController {
    private final AdminQueryService adminQueryService;

    public DeviceQueryController(AdminQueryService adminQueryService) {
        this.adminQueryService = adminQueryService;
    }

    @GetMapping("/devices")
    public List<DeviceSummaryView> devices(@RequestParam(name = "status", required = false) String status) {
        return adminQueryService.devices(status);
    }

    @GetMapping("/commands")
    public List<CommandSummaryView> commands() {
        return adminQueryService.commands();
    }

    @GetMapping("/alerts")
    public List<AlertSummaryView> alerts() {
        return adminQueryService.alerts();
    }

    @GetMapping("/traces")
    public List<TraceSummaryView> traces() {
        return adminQueryService.traces();
    }

    @GetMapping("/summary")
    public AnalyticsSummaryView summary() {
        return adminQueryService.summary();
    }
}
