package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.platformadministration.application.port.primary.TenantDataPort;
import com.warehouse.platformadministration.application.port.primary.TenantDevicePort;
import com.warehouse.platformadministration.application.port.primary.TenantOnboardingPort;
import com.warehouse.platformadministration.application.port.primary.command.EraseTenantDataCommand;
import com.warehouse.platformadministration.domain.exception.TenantDataErasureNotAllowedException;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.domain.model.TenantDataExport;
import com.warehouse.platformadministration.domain.model.TenantOnboarding;
import com.warehouse.platformadministration.domain.vo.OnboardingStep;
import com.warehouse.platformadministration.domain.vo.OnboardingStepType;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TenantOperationsControllerTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private final TenantOnboardingPort tenantOnboardingPort = mock(TenantOnboardingPort.class);

    private final TenantDevicePort tenantDevicePort = mock(TenantDevicePort.class);

    private final TenantDataPort tenantDataPort = mock(TenantDataPort.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new TenantOperationsController(tenantOnboardingPort, tenantDevicePort,
                tenantDataPort))
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .setControllerAdvice(new ExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnOnboardingProgress() throws Exception {
        when(tenantOnboardingPort.find(TENANT_ID)).thenReturn(new TenantOnboarding(TENANT_ID, List.of(
                new OnboardingStep(OnboardingStepType.DEPARTMENT, true, 2),
                new OnboardingStep(OnboardingStepType.TEST_SHIPMENT, false, 0))));

        mockMvc.perform(get("/tenants/20/onboarding"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedSteps").value(1))
                .andExpect(jsonPath("$.totalSteps").value(2))
                .andExpect(jsonPath("$.steps[0].type").value("DEPARTMENT"))
                .andExpect(jsonPath("$.steps[0].count").value(2));
    }

    @Test
    void shouldDownloadTenantExportAsAttachment() throws Exception {
        when(tenantDataPort.export(TENANT_ID)).thenReturn(new TenantDataExport(NOW, "owner",
                new TenantProfile(TENANT_ID, "Acme", "123", null, null, null, null, null, "INACTIVE", NOW),
                List.of(), List.of(), List.of(), List.of(), List.of(), new TenantShipmentSettings(Map.of("a", 1)),
                List.of()));

        mockMvc.perform(get("/tenants/20/data-export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("tenant-20-export-")))
                .andExpect(jsonPath("$.format").value("managerv2.tenant-export.v1"))
                .andExpect(jsonPath("$.tenant.companyName").value("Acme"))
                .andExpect(jsonPath("$.shipmentSettings.a").value(1));
    }

    @Test
    void shouldReportWhyErasureIsNotAllowed() throws Exception {
        when(tenantDataPort.erase(TENANT_ID, new EraseTenantDataCommand("Acme")))
                .thenThrow(new TenantDataErasureNotAllowedException(TenantDataErasure.TENANT_ACTIVE, "blocked"));

        mockMvc.perform(post("/tenants/20/data-erasure")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"confirmation\":\"Acme\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.properties.code").value("ERASURE_TENANT_ACTIVE"))
                .andExpect(jsonPath("$.properties.reason").value("TENANT_ACTIVE"));
    }

    @Test
    void shouldReturnNoContentWithoutPreviousErasure() throws Exception {
        when(tenantDataPort.findLastErasure(TENANT_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/tenants/20/data-erasure"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectInvalidDeviceStatus() throws Exception {
        org.mockito.Mockito.doThrow(new IllegalArgumentException("status")).when(tenantDevicePort)
                .changeDeviceStatus(TENANT_ID, "T-1", "LOST");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/tenants/20/devices/T-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"LOST\"}"))
                .andExpect(status().isBadRequest());
    }
}
