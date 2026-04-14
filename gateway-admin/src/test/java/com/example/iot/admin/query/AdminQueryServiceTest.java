package com.example.iot.admin.query;

import com.example.iot.common.query.DeviceSummaryView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminQueryServiceTest {
    @Test
    void returnsMappedDeviceSummaries() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        List<DeviceSummaryView> devices = service.devices();

        assertEquals(1, devices.size());
    }
}
