package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import java.time.Duration;

import com.warehouse.auth.application.port.secondary.RefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.service.AuthenticationServiceImpl;
import com.warehouse.auth.domain.service.RefreshTokenGenerator;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import com.warehouse.auth.infrastructure.adapter.secondary.SecurityContextServiceAdapter;

class CurrentTenantPortImplTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldGetTenantIdFromTenantAuthenticationToken() {
        final TenantId tenantId = TenantId.of(10001L);
        final SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(new UsernameTenantPasswordAuthenticationToken(
                new UserId(2100L),
                tenantId,
                "token",
                List.of()
        ));
        SecurityContextHolder.setContext(securityContext);
        final AuthenticationService authenticationService = new AuthenticationServiceImpl(
                mock(RefreshTokenRepository.class),
                mock(RefreshTokenGenerator.class),
                mock(UserRepository.class),
                Duration.ofSeconds(60),
                mock(UserEventPublisher.class),
                new SecurityContextServiceAdapter()
        );
        final CurrentTenantPort currentTenantPort = new CurrentTenantPortImpl(authenticationService);

        final TenantId currentTenantId = currentTenantPort.getCurrentTenantId();

        assertEquals(tenantId, currentTenantId);
    }
}
