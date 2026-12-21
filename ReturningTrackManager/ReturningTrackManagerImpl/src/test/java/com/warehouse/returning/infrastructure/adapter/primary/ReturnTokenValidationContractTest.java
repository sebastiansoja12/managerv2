package com.warehouse.returning.infrastructure.adapter.primary;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

class ReturnTokenValidationContractTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(6805406359141427429L);
    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f1c2b8e-3d4a-4f5b-9c6d-7e8f9a0b1c2d"));

    private final ReturnPort returnPort = mock(ReturnPort.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ReturnController(returnPort, Set.of(), mock(CurrentUserService.class)))
            .build();

    @Test
    void shouldAnswerDeliveryOperationValidationRequestInItsExpectedShape() throws Exception {
        when(returnPort.validateReturnToken(PROCESS_ID, SHIPMENT_ID, new ReturnToken("123456")))
                .thenReturn(ReturnTokenValidation.valid(SHIPMENT_ID));

        mockMvc.perform(post("/returns/token/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contract("contract/return-token-validation-request.json")))
                .andExpect(status().isOk())
                .andExpect(content().json(contract("contract/return-token-validation-response.json"), true));
    }

    @Test
    void shouldPassNoProcessWhenCallerOmitsProcessId() throws Exception {
        when(returnPort.validateReturnToken(null, SHIPMENT_ID, new ReturnToken("123456")))
                .thenReturn(ReturnTokenValidation.valid(SHIPMENT_ID));

        mockMvc.perform(post("/returns/token/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shipmentId\":6805406359141427429,\"returnToken\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(contract("contract/return-token-validation-response.json"), true));
    }

    private String contract(final String path) throws IOException {
        return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
    }
}
