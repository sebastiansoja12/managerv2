package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.palletDelivery;
import static com.warehouse.delivery.domain.model.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DeliveryReadModelRebuildApiServiceAdapterTest {

    private static final TenantId TENANT_ID = TenantId.of(7L);

    @Test
    void shouldRebuildReadModelsAsTenant() {
        final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
        final DeliveryReadModelRepository readModelRepository = mock(DeliveryReadModelRepository.class);
        final AtomicReference<Authentication> authentication = new AtomicReference<>();
        final LocalDate dateFrom = LocalDate.of(2026, 12, 1);
        final LocalDate dateTo = LocalDate.of(2026, 12, 31);
        when(deliveryRepository.findAllCreatedBetween(dateFrom.atStartOfDay(), dateTo.plusDays(1).atStartOfDay()))
                .thenAnswer(invocation -> {
                    authentication.set(SecurityContextHolder.getContext().getAuthentication());
                    return List.of(shipmentDelivery(), palletDelivery());
                });
        final DeliveryReadModelRebuildApiServiceAdapter adapter = new DeliveryReadModelRebuildApiServiceAdapter(
                new DeliveryReadModelPortImpl(deliveryRepository, readModelRepository,
                        mock(DomainEventPublisher.class), Clock.systemUTC()), new TenantContext());

        final int rebuilt = adapter.rebuildReadModels(TENANT_ID, dateFrom, dateTo);

        assertThat(rebuilt).isEqualTo(2);
        assertThat(authentication.get().getPrincipal()).isEqualTo(TENANT_ID);
        verify(readModelRepository, times(2)).sync(any());
    }
}
