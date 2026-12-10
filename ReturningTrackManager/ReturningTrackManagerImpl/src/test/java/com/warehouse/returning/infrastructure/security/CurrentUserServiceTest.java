package com.warehouse.returning.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.warehouse.returning.AuthenticatedCaller;
import com.warehouse.returning.domain.vo.OperatorId;

class CurrentUserServiceTest {

    private final CurrentUserService currentUserService = new CurrentUserService();

    @AfterEach
    void tearDown() {
        AuthenticatedCaller.clear();
    }

    @Test
    void shouldReadOperatorAndAccessTokenFromSecurityContext() {
        AuthenticatedCaller.authenticate(new OperatorId(7L));

        assertThat(currentUserService.currentOperatorId()).isEqualTo(new OperatorId(7L));
        assertThat(currentUserService.accessToken()).contains(AuthenticatedCaller.ACCESS_TOKEN);
    }

    @Test
    void shouldRejectOperatorLookupWithoutAuthentication() {
        assertThatThrownBy(currentUserService::currentOperatorId)
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Operator ID is required");
        assertThat(currentUserService.accessToken()).isEmpty();
    }

    @Test
    void shouldRejectOperatorLookupWhenTokenHasNoOperator() {
        AuthenticatedCaller.authenticate(null);

        assertThatThrownBy(currentUserService::currentOperatorId)
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Operator ID is required");
    }
}
