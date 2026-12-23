package com.warehouse.returning.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.warehouse.returning.AuthenticatedCaller;
import com.warehouse.returning.domain.vo.TenantId;

class CurrentUserServiceTest {

    private final CurrentUserService currentUserService = new CurrentUserService();

    @AfterEach
    void tearDown() {
        AuthenticatedCaller.clear();
    }

    @Test
    void shouldReadTenantAndAccessTokenFromSecurityContext() {
        AuthenticatedCaller.authenticate(new TenantId(7L));

        assertThat(currentUserService.currentTenantId()).isEqualTo(new TenantId(7L));
        assertThat(currentUserService.accessToken()).contains(AuthenticatedCaller.ACCESS_TOKEN);
    }

    @Test
    void shouldRejectTenantLookupWithoutAuthentication() {
        assertThatThrownBy(currentUserService::currentTenantId)
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Tenant ID is required");
        assertThat(currentUserService.accessToken()).isEmpty();
    }

    @Test
    void shouldRejectTenantLookupWhenTokenHasNoTenant() {
        AuthenticatedCaller.authenticate(null);

        assertThatThrownBy(currentUserService::currentTenantId)
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Tenant ID is required");
    }
}
