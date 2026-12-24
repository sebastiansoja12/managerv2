package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.returning.domain.vo.ReturnRequestTenant;

class TenantReturnsServiceAdapterTest {

    private final TenantApiService tenantApiService = mock(TenantApiService.class);
    private final TenantConfigurationApiService configurationApiService = mock(TenantConfigurationApiService.class);
    private final TenantReturnsServiceAdapter adapter = new TenantReturnsServiceAdapter(tenantApiService,
            configurationApiService, new TenantContext());

    @Test
    void shouldAcceptReturnsWhenTenantIsActiveAndHasFeature() {
        when(tenantApiService.isActive(new TenantId(7L))).thenReturn(true);
        when(configurationApiService.getCurrentFeatures()).thenAnswer(invocation ->
                ((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication())
                        .getTenantId().equals(new TenantId(7L)) ? Set.of(Feature.RETURN_SHIPMENTS) : Set.of());

        assertThat(adapter.acceptsReturns(new TenantId(7L))).isTrue();
    }

    @Test
    void shouldNotAcceptReturnsForInactiveTenant() {
        when(tenantApiService.isActive(new TenantId(7L))).thenReturn(false);

        assertThat(adapter.acceptsReturns(new TenantId(7L))).isFalse();
        verifyNoInteractions(configurationApiService);
    }

    @Test
    void shouldListOnlyTenantsWithReturns() {
        when(tenantApiService.findActiveTenants()).thenReturn(Set.of(new TenantIdDto(7L), new TenantIdDto(8L)));
        when(tenantApiService.isActive(new TenantId(7L))).thenReturn(true);
        when(tenantApiService.isActive(new TenantId(8L))).thenReturn(true);
        when(configurationApiService.getCurrentFeatures()).thenAnswer(invocation ->
                ((UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication())
                        .getTenantId().equals(new TenantId(7L)) ? Set.of(Feature.RETURN_SHIPMENTS) : Set.of());
        when(tenantApiService.getById(new TenantId(7L))).thenReturn(new TenantDto(new TenantId(7L), null,
                null, false, false, false, null, null, "Fast Parcel", null, null, null, null, null, null, null));

        assertThat(adapter.findTenantsAcceptingReturns())
                .containsExactly(new ReturnRequestTenant(new TenantId(7L), "Fast Parcel"));
    }
}
