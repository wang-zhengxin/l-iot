package com.example.iot.admin.api;

import com.example.iot.admin.query.AdminQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceQueryController.class)
class DeviceQueryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminQueryService adminQueryService;

    @Test
    void devicesEndpointReturnsOk() throws Exception {
        given(adminQueryService.devices(null)).willReturn(List.of());

        mockMvc.perform(get("/api/admin/devices"))
            .andExpect(status().isOk());
    }
}
