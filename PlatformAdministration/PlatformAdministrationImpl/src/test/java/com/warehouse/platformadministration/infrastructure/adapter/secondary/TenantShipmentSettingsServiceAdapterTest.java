package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import tools.jackson.databind.json.JsonMapper;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantShipmentSettingsServiceAdapterTest {

    private static final TenantScope SCOPE = new TenantScope(TenantId.of(20L), new UserId(5L));

    private final TenantConfigurationApiService tenantConfigurationApiService = mock(TenantConfigurationApiService.class);

    private final TenantShipmentSettingsServiceAdapter adapter = new TenantShipmentSettingsServiceAdapter(
            tenantConfigurationApiService, new TenantScopeExecutor(new TenantContext()), JsonMapper.builder().configureForJackson2().build());

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReadConfigurationInsideTenantContext() {
        final AtomicReference<TenantId> tenantDuringCall = new AtomicReference<>();
        when(tenantConfigurationApiService.getCurrentShipmentConfiguration()).thenAnswer(invocation -> {
            tenantDuringCall.set(((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext()
                    .getAuthentication()).getTenantId());
            return null;
        });

        assertThat(adapter.find(SCOPE)).isEmpty();
        assertThat(tenantDuringCall.get()).isEqualTo(TenantId.of(20L));
    }
}
