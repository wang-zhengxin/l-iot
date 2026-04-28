package com.example.iot.admin.api;

import com.example.iot.admin.command.AdminCommandService;
import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.query.CommandSummaryView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class DeviceCommandController {
    private final AdminCommandService adminCommandService;

    public DeviceCommandController(AdminCommandService adminCommandService) {
        this.adminCommandService = adminCommandService;
    }

    @PostMapping("/commands")
    public ResponseEntity<CommandSummaryView> create(@RequestBody CommandRequest request) {
        CommandRecord record = adminCommandService.create(request);
        return ResponseEntity.accepted().body(new CommandSummaryView(
            record.commandId(),
            record.deviceId(),
            record.commandName(),
            record.status().name(),
            record.failureReason()
        ));
    }
}
