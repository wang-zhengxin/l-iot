package com.example.iot.admin.api;

import com.example.iot.admin.command.AdminCommandService;
import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.mock;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DeviceCommandControllerTest {
    private MockMvc mockMvc;
    private AdminCommandService adminCommandService;

    @BeforeEach
    void setUp() {
        adminCommandService = mock(AdminCommandService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DeviceCommandController(adminCommandService))
            .setMessageConverters(new org.springframework.http.converter.json.MappingJackson2HttpMessageConverter(new ObjectMapper().findAndRegisterModules()))
            .build();
    }

    @Test
    void commandsEndpointAcceptsCommandRequest() throws Exception {
        given(adminCommandService.create(any())).willReturn(new CommandRecord(
            "cmd-1",
            "trace-1",
            "PK-1",
            "dev-1",
            "REBOOT",
            Map.of("mode", "safe"),
            CommandStatus.PENDING,
            Instant.parse("2026-04-21T00:00:00Z"),
            null,
            null,
            null
        ));

        mockMvc.perform(post("/api/admin/commands")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productKey": "PK-1",
                      "deviceId": "dev-1",
                      "commandName": "REBOOT",
                      "payload": {
                        "mode": "safe"
                      }
                    }
                    """))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.commandId").value("cmd-1"))
            .andExpect(jsonPath("$.deviceId").value("dev-1"))
            .andExpect(jsonPath("$.commandName").value("REBOOT"))
            .andExpect(jsonPath("$.status").value("PENDING"));

        ArgumentCaptor<CommandRequest> requestCaptor = ArgumentCaptor.forClass(CommandRequest.class);
        then(adminCommandService).should().create(requestCaptor.capture());
        assertEquals(new CommandRequest("PK-1", "dev-1", "REBOOT", Map.of("mode", "safe")), requestCaptor.getValue());
    }
}
