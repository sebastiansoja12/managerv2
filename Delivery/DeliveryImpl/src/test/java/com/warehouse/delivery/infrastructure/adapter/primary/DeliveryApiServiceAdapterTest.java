package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryConditionsDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryStepDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.port.secondary.SignatureRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.model.Signature;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DeliveryApiServiceAdapterTest {

    private static final DeliveryTargetDto SHIPMENT_TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");
    private static final DeliveryTargetDto PALLET_TARGET = new DeliveryTargetDto(DeliveryTargetType.PALLET, "PAL-1");

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final SignatureRepository signatureRepository = mock(SignatureRepository.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final DeliveryApiService deliveryApiService = new DeliveryApiServiceAdapter(
            new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                    new DeliveryChangeService(deliveryFinder, deliveryRepository, mock(DomainEventPublisher.class)),
                    new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
            new DeliverySignaturePortImpl(deliveryFinder, signatureRepository), new DeliveryApiDtoMapper());

    @Test
    void shouldReturnLatestDeliveryOfShipmentWithItsAttempts() {
        final Delivery delivery = delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.LOCKER, true);
        delivery.assignCourier(COURIER);
        delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, "Damaged", BY_COURIER);
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(delivery));

        final DeliveryDto found = deliveryApiService.getLatestDelivery(SHIPMENT_TARGET);

        assertThat(found).isEqualTo(new DeliveryDto(delivery.deliveryId(), SHIPMENT_TARGET,
                DeliveryStatus.IN_PROGRESS, null,
                new DeliveryRouteDto(ORIGIN, PickupMethod.COURIER, null, DESTINATION, DeliveryMethod.LOCKER,
                        PICKUP_POINT),
                ORIGIN, COURIER.supplierId(), COURIER.vehicleId(), new DeliveryConditionsDto(true, null, null),
                delivery.snapshot().createdAt(), null,
                List.of(new DeliveryStepDto(stepId(delivery, 1), 1, DeliveryStepStatus.CREATED, null,
                                delivery.snapshot().createdAt(), null, null),
                        new DeliveryStepDto(stepId(delivery, 2), 2, DeliveryStepStatus.ATTEMPT_FAILED,
                                DeliveryAttemptResult.REJECTED, OCCURRED_AT, COURIER.supplierId(), "Damaged"))));
    }

    @Test
    void shouldReturnActiveDeliveryOfPallet() {
        final Delivery delivery = palletDelivery();
        when(deliveryRepository.findActiveByTarget(PALLET)).thenReturn(Optional.of(delivery));

        final Optional<DeliveryDto> found = deliveryApiService.findActiveDelivery(PALLET_TARGET);

        assertThat(found).hasValueSatisfying(active -> {
            assertThat(active.deliveryId()).isEqualTo(delivery.deliveryId());
            assertThat(active.target()).isEqualTo(PALLET_TARGET);
            assertThat(active.supplierId()).isNull();
            assertThat(active.vehicleId()).isNull();
        });
    }

    @Test
    void shouldReturnNothingWhenTargetHasNoActiveDelivery() {
        when(deliveryRepository.findActiveByTarget(SHIPMENT)).thenReturn(Optional.empty());

        assertThat(deliveryApiService.findActiveDelivery(SHIPMENT_TARGET)).isEmpty();
    }

    @Test
    void shouldFindLatestDeliveryOfShipment() {
        final Delivery delivery = signedDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(delivery));

        assertThat(deliveryApiService.findLatestDelivery(SHIPMENT_TARGET))
                .hasValueSatisfying(latest -> assertThat(latest.deliveryId()).isEqualTo(delivery.deliveryId()));
    }

    @Test
    void shouldFindNothingWhenTargetHasNoDelivery() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of());

        assertThat(deliveryApiService.findLatestDelivery(SHIPMENT_TARGET)).isEmpty();
    }

    @Test
    void shouldReportMissingDeliveryOfTarget() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of());

        assertThatThrownBy(() -> deliveryApiService.getLatestDelivery(SHIPMENT_TARGET))
                .isInstanceOf(DeliveryNotFoundException.class);
    }

    @Test
    void shouldRegisterRecipientSignature() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(signedDelivery()));

        deliveryApiService.registerRecipientSignature(new RecipientSignatureDto(SHIPMENT_TARGET,
                new SignatureId(77L), "Anna", "drawing"));

        verify(signatureRepository).save(any(Signature.class));
    }
}
