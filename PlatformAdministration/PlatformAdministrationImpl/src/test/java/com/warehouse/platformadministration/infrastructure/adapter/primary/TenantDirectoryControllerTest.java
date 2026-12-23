package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.platformadministration.application.port.primary.TenantDirectoryPort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TenantDirectoryControllerTest {

    private final TenantDirectoryPort tenantDirectoryPort = mock(TenantDirectoryPort.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new TenantDirectoryController(tenantDirectoryPort))
                .setControllerAdvice(new ExceptionHandler()).build();
    }

    @Test
    void shouldReturnTenantUsersInGuiContract() throws Exception {
        when(tenantDirectoryPort.findUsers(TenantId.of(1L))).thenReturn(List.of(new TenantUser(new UserId(5L),
                "jkowalski", "Jan", "Kowalski", "jan@test.pl", "ADMIN", new DepartmentCode("KT1"), false)));

        mockMvc.perform(get("/tenants/1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId.value").value(5))
                .andExpect(jsonPath("$[0].role").value("ADMIN"))
                .andExpect(jsonPath("$[0].departmentCode").value("KT1"));
    }

    @Test
    void shouldCreateDepartmentAndReturnItsCode() throws Exception {
        when(tenantDirectoryPort.createDepartment(eq(TenantId.of(1L)), any())).thenReturn(new DepartmentCode("KT2"));

        mockMvc.perform(post("/tenants/1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"departmentCode":"KT2","city":"Katowice","street":"Testowa 1","postalCode":"40-001",
                                 "countryCode":"PL","taxId":"1234567890","telephoneNumber":"+48123456789",
                                 "openingHours":"08:00-16:00","email":"kt2@test.pl","departmentType":"BRANCH"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value("KT2"));
    }

    @Test
    void shouldRejectIncompleteDepartment() throws Exception {
        mockMvc.perform(post("/tenants/1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departmentCode\":\"KT2\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(tenantDirectoryPort);
    }

    @Test
    void shouldRejectUnknownUserRole() throws Exception {
        mockMvc.perform(post("/tenants/1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Jan","lastName":"Kowalski","username":"jkowalski",
                                 "email":"jan@test.pl","role":"OWNER","departmentCode":"KT1","language":"pl"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundForUnknownTenant() throws Exception {
        when(tenantDirectoryPort.findCouriers(TenantId.of(99L))).thenThrow(new TenantNotFoundException(TenantId.of(99L)));

        mockMvc.perform(get("/tenants/99/couriers"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.properties.code").value("TENANT_NOT_FOUND"));
    }
}
