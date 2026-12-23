package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary;

import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.application.port.primary.TenantPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TenantControllerTest {

    private final JsonMapper objectMapper = JsonMapper.builder().configureForJackson2()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build();

    private TenantPort tenantPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.tenantPort = mock(TenantPort.class);
        this.mockMvc = MockMvcBuilders.standaloneSetup(new TenantController(this.tenantPort))
                .setControllerAdvice(new ExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter(this.objectMapper))
                .build();
    }

    @Test
    void shouldReturn400WhenCreatingTenantWithNonPositivePaymentDeadline() throws Exception {
        this.mockMvc.perform(post("/tenants").contentType(MediaType.APPLICATION_JSON)
                        .content(withPaymentDeadline(this.objectMapper.writeValueAsString(
                                TenantTestFixtures.createApiRequest()), 0)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(this.tenantPort);
    }

    @Test
    void shouldReturn400WhenUpdatingTenantWithNonPositivePaymentDeadline() throws Exception {
        this.mockMvc.perform(put("/tenants/10001").contentType(MediaType.APPLICATION_JSON)
                        .content(withPaymentDeadline(this.objectMapper.writeValueAsString(
                                TenantTestFixtures.updateApiRequest()), -1)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(this.tenantPort);
    }

    private String withPaymentDeadline(final String json, final int hours) {
        assertThat(json).contains("\"paymentDeadlineHours\":72");
        return json.replace("\"paymentDeadlineHours\":72", "\"paymentDeadlineHours\":" + hours);
    }
}
