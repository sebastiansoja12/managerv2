package com.warehouse.shipment;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.PickupPointServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.application.service.DestinationDepartmentResolver;
import com.warehouse.shipment.application.service.ShipmentDepartmentResolutionService;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ShipmentDepartmentResolutionServiceTest {

    private final PickupPointServicePort pickupPointServicePort = mock(PickupPointServicePort.class);

    private final ShipmentCreateCommand command = mock(ShipmentCreateCommand.class);

    private final DestinationDepartmentResolver destinationDepartmentResolver =
            mock(DestinationDepartmentResolver.class);

    private final ShipmentReadModelRepository shipmentReadModelRepository = mock(ShipmentReadModelRepository.class);

    private final DepartmentServicePort departmentServicePort = mock(DepartmentServicePort.class);

    private final ShipmentDepartmentResolutionService service = new ShipmentDepartmentResolutionService(
            pickupPointServicePort, mock(TenantContextProvider.class), destinationDepartmentResolver,
            shipmentReadModelRepository, departmentServicePort);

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
    void shouldLeaveOriginDepartmentUnknownForExternalShipment() {
        when(command.getPickupMethod()).thenReturn(PickupMethod.COURIER);
        when(command.getSource()).thenReturn(ShipmentSource.EXTERNAL);

        final Result<DepartmentId, ErrorCode> result = service.resolveOriginDepartmentId(command);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getSuccess()).isNull();
    }

    @Test
    void shouldInheritActiveSourceDepartmentsForDerivedShipments() {
        final ShipmentId sourceShipmentId = new ShipmentId(10L);
        when(shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(new DepartmentId(4L), new DepartmentId(8L), null, null, null)));
        when(departmentServicePort.isActive(any())).thenReturn(true);

        assertThat(service.resolveSameRouteDestinationDepartmentId(sourceShipmentId, RECIPIENT_ADDRESS))
                .isEqualTo(new DepartmentId(8L));
        assertThat(service.resolveReversedRouteDestinationDepartmentId(sourceShipmentId, RECIPIENT_ADDRESS))
                .isEqualTo(new DepartmentId(4L));
        assertThat(service.resolveSameRouteDestinationDepartmentId(new ShipmentId(11L), RECIPIENT_ADDRESS)).isNull();
        verifyNoInteractions(destinationDepartmentResolver);
    }

    @Test
    void shouldResolveNewDeliveringDepartmentForReturnWhenSourceOriginDepartmentIsNoLongerActive() {
        final ShipmentId sourceShipmentId = new ShipmentId(10L);
        final DepartmentId archivedOriginDepartmentId = new DepartmentId(4L);
        when(shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(archivedOriginDepartmentId, new DepartmentId(8L), null, null, null)));
        when(departmentServicePort.isActive(archivedOriginDepartmentId)).thenReturn(false);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS)).thenReturn(Result.success(new DepartmentId(9L)));

        final DepartmentId returnDepartmentId =
                service.resolveReversedRouteDestinationDepartmentId(sourceShipmentId, RECIPIENT_ADDRESS);

        assertThat(returnDepartmentId).isEqualTo(new DepartmentId(9L)).isNotEqualTo(archivedOriginDepartmentId);
    }

    @Test
    void shouldLeaveReturnDepartmentEmptyWhenOriginIsInactiveAndAddressCannotBeResolved() {
        final ShipmentId sourceShipmentId = new ShipmentId(10L);
        when(shipmentReadModelRepository.findDeliveryDetails(sourceShipmentId)).thenReturn(Optional.of(
                new ShipmentDeliveryDetails(new DepartmentId(4L), new DepartmentId(8L), null, null, null)));
        when(departmentServicePort.isActive(new DepartmentId(4L))).thenReturn(false);
        when(destinationDepartmentResolver.resolve(RECIPIENT_ADDRESS)).thenReturn(Result.success(null));

        assertThat(service.resolveReversedRouteDestinationDepartmentId(sourceShipmentId, RECIPIENT_ADDRESS)).isNull();
    }
}
