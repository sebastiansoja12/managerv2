package com.warehouse.shipment;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.DeliveryDepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.PickupPointServicePort;
import com.warehouse.shipment.application.service.DestinationDepartmentResolver;
import com.warehouse.shipment.application.service.ShipmentDepartmentResolutionService;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ShipmentDepartmentResolutionServiceTest {

    private final PickupPointServicePort pickupPointServicePort = mock(PickupPointServicePort.class);

    private final ShipmentCreateCommand command = mock(ShipmentCreateCommand.class);

    private final DestinationDepartmentResolver destinationDepartmentResolver =
            mock(DestinationDepartmentResolver.class);

    private final DeliveryDepartmentServicePort deliveryDepartmentServicePort =
            mock(DeliveryDepartmentServicePort.class);

    private final ShipmentDepartmentResolutionService service = new ShipmentDepartmentResolutionService(
            pickupPointServicePort, mock(TenantContextProvider.class), destinationDepartmentResolver,
            deliveryDepartmentServicePort);

    private static final Address RECIPIENT_ADDRESS = new Address("Warszawa", "Długa 1", "00-001", CountryCode.PL);

    @Test
    void shouldResolveTargetDepartmentOfCourierShipmentFromRecipientAddress() {
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.COURIER);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS)).thenReturn(Result.success(new DepartmentId(8L)));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                ShipmentValidationRules.defaults());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isEqualTo(new DepartmentId(8L));
        verifyNoInteractions(pickupPointServicePort);
    }

    @Test
    void shouldLeaveTargetDepartmentOfCourierShipmentEmptyWhenItCannotBeResolved() {
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.COURIER);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS)).thenReturn(Result.success(null));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                ShipmentValidationRules.defaults());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isNull();
    }

    @Test
    void shouldAcceptCourierShipmentWithoutDepartmentWhenDepartmentLookupIsUnavailable() {
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.COURIER);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS))
                .thenReturn(Result.failure(ErrorCode.SERVICE_UNAVAILABLE));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                ShipmentValidationRules.defaults());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isNull();
    }

    @Test
    void shouldRejectCourierShipmentWhenRecipientAddressIsNotFound() {
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.COURIER);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS))
                .thenReturn(Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                ShipmentValidationRules.defaults());

        assertThat(result.getFailure()).isEqualTo(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND);
    }

    @Test
    void shouldAcceptNotFoundRecipientAddressWhenAddressValidationIsDisabled() {
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.COURIER);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS))
                .thenReturn(Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                new ShipmentValidationRules(false, false, true));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isNull();
    }

    @Test
    void shouldLeaveDepartmentEmptyOutsideCreationWhenAddressIsNotFound() {
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS))
                .thenReturn(Result.failure(ErrorCode.RECIPIENT_ADDRESS_NOT_FOUND));

        assertThat(service.resolveCourierDestinationDepartmentId(RECIPIENT_ADDRESS)).isEmpty();
    }

    @Test
    void shouldNotResolveTargetDepartmentOfPickupPointShipmentFromAddress() {
        final PickupPointId pickupPointId = new PickupPointId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        when(command.getDeliveryMethod()).thenReturn(DeliveryMethod.LOCKER);
        when(command.getDeliveryPickupPointId()).thenReturn(pickupPointId);
        when(pickupPointServicePort.findDepartmentId(pickupPointId)).thenReturn(Optional.of(new DepartmentId(5L)));

        final Result<DepartmentId, ErrorCode> result = service.resolveTargetDepartmentId(command, RECIPIENT_ADDRESS,
                ShipmentValidationRules.defaults());

        assertThat(result.getSuccess()).isEqualTo(new DepartmentId(5L));
        verifyNoInteractions(destinationDepartmentResolver);
    }

    @Test
    void shouldSendReturnToDepartmentWhereReturnedShipmentWasPosted() {
        when(deliveryDepartmentServicePort.findOriginDepartmentId(new ShipmentId(10L)))
                .thenReturn(Optional.of(new DepartmentId(1L)));

        assertThat(service.resolveReturnDestinationDepartmentId(new ShipmentId(10L))).contains(new DepartmentId(1L));
        verifyNoInteractions(destinationDepartmentResolver);
    }

    @Test
    void shouldTakeDepartmentOfDeliveredShipmentFromItsDelivery() {
        when(deliveryDepartmentServicePort.findDestinationDepartmentId(new ShipmentId(10L)))
                .thenReturn(Optional.of(new DepartmentId(2L)));

        assertThat(service.resolveDeliveryDepartmentId(new ShipmentId(10L))).contains(new DepartmentId(2L));
        verifyNoInteractions(destinationDepartmentResolver);
    }

    @Test
    void shouldLeaveOriginDepartmentUnknownForExternalShipment() {
        when(command.getPickupMethod()).thenReturn(PickupMethod.COURIER);
        when(command.getSource()).thenReturn(ShipmentSource.EXTERNAL);

        final Result<DepartmentId, ErrorCode> result = service.resolveOriginDepartmentId(command);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isNull();
    }
}
