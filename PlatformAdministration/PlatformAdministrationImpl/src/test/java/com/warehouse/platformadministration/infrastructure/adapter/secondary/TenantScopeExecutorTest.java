package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

class TenantScopeExecutorTest {

    private final TenantScopeExecutor tenantScopeExecutor = new TenantScopeExecutor(new TenantContext());

    @Test
    void shouldRunOperationInSelectedTenantContext() {
        final TenantScope tenantScope = new TenantScope(TenantId.of(10L), new UserId(5L));

        final UsernameTenantPasswordAuthenticationToken authentication = tenantScopeExecutor.execute(tenantScope,
                () -> (UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication());

        assertThat(authentication.getTenantId()).isEqualTo(TenantId.of(10L));
        assertThat(authentication.getPrincipal()).isEqualTo(new UserId(5L));
    }
}
