package com.warehouse.auth.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.application.service.JwtService;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;

class ServiceTokenApiServiceAdapterTest {

    private final JwtService jwtService = mock(JwtService.class);

    @Test
    void shouldIssueOneMinuteTokenForPublicReturnRequests() {
        final OperatorId operatorId = new OperatorId(7L);
        final DepartmentId departmentId = new DepartmentId(3L);
        doReturn("service-jwt").when(jwtService)
                .generateServiceToken(operatorId, departmentId, "public-return-request", 60_000L);

        final String token = new ServiceTokenApiServiceAdapter(jwtService)
                .issueReturnRequestToken(operatorId, departmentId);

        assertThat(token).isEqualTo("service-jwt");
    }
}
