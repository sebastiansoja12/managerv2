package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.UserIdDto;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantUserServiceAdapterTest {

    private static final TenantScope TENANT_SCOPE = new TenantScope(TenantId.of(20L), new UserId(5L));

    private final UserApiService userApiService = mock(UserApiService.class);

    private final TenantUserServiceAdapter adapter = new TenantUserServiceAdapter(userApiService,
            new TenantScopeExecutor(new TenantContext()));

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReadUsersInsideSelectedTenantContext() {
        final AtomicReference<TenantId> tenantDuringCall = new AtomicReference<>();
        when(userApiService.findAll()).thenAnswer(invocation -> {
            tenantDuringCall.set(currentTenantId());
            return List.of();
        });

        adapter.findAll(TENANT_SCOPE);

        assertThat(tenantDuringCall.get()).isEqualTo(TenantId.of(20L));
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldCreateUserInsideSelectedTenantContext() {
        final AtomicReference<TenantId> tenantDuringCall = new AtomicReference<>();
        when(userApiService.createTenantUser(eq(TenantId.of(20L)), any())).thenAnswer(invocation -> {
            tenantDuringCall.set(currentTenantId());
            return new UserIdDto(99L);
        });

        final UserId userId = adapter.create(TENANT_SCOPE, new CreateTenantUserCommand("Jan", "Kowalski",
                "jkowalski", "jan@test.pl", "USER", new DepartmentCode("KT1"), "pl"));

        assertThat(userId).isEqualTo(new UserId(99L));
        assertThat(tenantDuringCall.get()).isEqualTo(TenantId.of(20L));
    }

    private TenantId currentTenantId() {
        return ((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication())
                .getTenantId();
    }
}
