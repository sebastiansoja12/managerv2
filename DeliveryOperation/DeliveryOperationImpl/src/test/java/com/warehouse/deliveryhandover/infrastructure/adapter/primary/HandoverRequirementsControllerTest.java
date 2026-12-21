package com.warehouse.deliveryhandover.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPort;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPortImpl;
import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;

class HandoverRequirementsControllerTest {

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldAnswerWhetherHandoverTokenIsRequired(final boolean required) throws Exception {
        final OperatorConfigurationServicePort operatorConfigurationServicePort =
                mock(OperatorConfigurationServicePort.class);
        when(operatorConfigurationServicePort.getReceiverPolicy())
                .thenReturn(new ReceiverPolicy(required, !required, required));
        final HandoverRequirementsPort handoverRequirementsPort =
                new HandoverRequirementsPortImpl(operatorConfigurationServicePort);
        final MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new HandoverRequirementsController(handoverRequirementsPort)).build();

        mockMvc.perform(get("/terminal/handover/requirements"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"handoverTokenRequired\":" + required
                        + ",\"allowNeighbourDelivery\":" + !required
                        + ",\"allowSafePlaceDelivery\":" + required + "}", true));
    }

    @Test
    void shouldRequireAuthenticatedUser() {
        assertThat(HandoverRequirementsController.class.isAnnotationPresent(AccessUserControl.class)).isTrue();
    }
}
