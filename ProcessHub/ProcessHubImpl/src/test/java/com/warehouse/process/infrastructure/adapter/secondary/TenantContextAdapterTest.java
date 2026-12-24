package com.warehouse.process.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantDetails;

class TenantContextAdapterTest {

    private static final TenantId TENANT_ID = TenantId.of(10L);

    private final TenantContext tenantContext = mock(TenantContext.class);

    private final TenantContextAdapter adapter = new TenantContextAdapter(
            () -> Optional.of(new TenantDetails(TENANT_ID, null, null)), tenantContext);

    @Test
    void shouldReturnTenantOfCurrentContext() {
        assertThat(adapter.getCurrentTenantId()).isEqualTo(TENANT_ID);
    }

    @Test
    void shouldRunOperationInContextOfGivenTenant() {
        final Runnable operation = mock(Runnable.class);

        adapter.runAs(TENANT_ID, operation);

        verify(tenantContext).runAs(TENANT_ID, operation);
    }
}
