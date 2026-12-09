package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.auth.infrastructure.dto.CurrentUserAuthenticationDto;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.domain.vo.ClientReturnRequester;

class ReturningTrackManagerAuthorizationTest {

    private final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
    private final ServiceTokenApiService serviceTokenApiService = mock(ServiceTokenApiService.class);
    private final OperatorContext operatorContext = new OperatorContext();
    private final ReturningTrackManagerAuthorization authorization =
            new ReturningTrackManagerAuthorization(currentUserApiService, serviceTokenApiService);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldUseSignedInUserTokenWhenPresent() {
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto("user-jwt", null));

        final String header = operatorContext.runAs(new OperatorId(7L), new UserId(55L), new DepartmentId(3L),
                authorization::bearerToken);

        assertThat(header).isEqualTo("Bearer user-jwt");
        verify(serviceTokenApiService, never()).issueReturnRequestToken(any(), any());
    }

    @Test
    void shouldIssueServiceTokenInsideOperatorContext() {
        when(serviceTokenApiService.issueReturnRequestToken(new OperatorId(7L), new DepartmentId(3L)))
                .thenReturn("service-jwt");

        final String header = operatorContext.runAs(new OperatorId(7L), ClientReturnRequester.USER_ID,
                new DepartmentId(3L), authorization::bearerToken);

        assertThat(header).isEqualTo("Bearer service-jwt");
        verify(currentUserApiService, never()).getCurrentUserAuthentication();
    }
}
