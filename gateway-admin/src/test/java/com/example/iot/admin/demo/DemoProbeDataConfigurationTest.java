package com.example.iot.admin.demo;

import com.example.iot.admin.GatewayAdminApplication;
import com.example.iot.admin.query.AdminQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
    classes = GatewayAdminApplication.class,
    properties = {
        "demo.probe.seed.enabled=true",
        "gateway.events.projection.enabled=false",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:schema.sql"
    }
)
class DemoProbeDataConfigurationTest {
    @Autowired
    private AdminQueryService adminQueryService;

    @Test
    void seedsProbeCredentialsWithoutFakeRuntimeData() {
        assertTrue(adminQueryService.devices().stream().anyMatch(device -> device.deviceId().equals("probe-001")));
        assertEquals(0, adminQueryService.traces().size());
        assertEquals(0, adminQueryService.commands().size());
        assertEquals(0, adminQueryService.alerts().size());
    }
}
