package com.warehouse.asyncjob.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.warehouse.asyncjob.domain.enumeration.ReadModelType;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.api.DeliveryReadModelRebuildApiService;

class DeliveryTargetReadModelRebuildServiceAdapterTest {

    @Test
    void shouldRebuildDeliveryReadModelsOfTenant() {
        final DeliveryReadModelRebuildApiService rebuildApiService = mock(DeliveryReadModelRebuildApiService.class);
        final DeliveryTargetReadModelRebuildServiceAdapter adapter =
                new DeliveryTargetReadModelRebuildServiceAdapter(rebuildApiService);
        final LocalDate dateFrom = LocalDate.of(2026, 12, 1);
        final LocalDate dateTo = LocalDate.of(2026, 12, 31);

        adapter.rebuild(TenantId.of(7L), dateFrom, dateTo);

        assertThat(adapter.type()).isEqualTo(ReadModelType.DELIVERY);
        verify(rebuildApiService).rebuildReadModels(TenantId.of(7L), dateFrom, dateTo);
    }
}
