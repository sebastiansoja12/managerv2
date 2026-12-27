package com.warehouse.logistics.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.CollectShipmentDeliveryRequest;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.logistics.application.service.CollectAssignmentValidator;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.application.service.ShipmentCollectValidationService;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.exception.InvalidSupplierException;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentCollectPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber OWN = new TrackingNumber("TRK-001");
    private static final TrackingNumber FOREIGN = new TrackingNumber("TRK-002");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final SupplierId COURIER = new SupplierId(4L);
    private static final SupplierId ANOTHER_COURIER = new SupplierId(3L);
    private static final VehicleId VEHICLE_ID = new VehicleId(9L);

    private final DeliveryCollectServicePort deliveryCollectServicePort = mock(DeliveryCollectServicePort.class);
    private final DeliveryServicePort deliveryServicePort = mock(DeliveryServicePort.class);
    private final ProcessHubServicePort processHubServicePort = mock(ProcessHubServicePort.class);
    private final SupplierServicePort supplierServicePort = mock(SupplierServicePort.class);
    private final TenantConfigurationServicePort tenantConfigurationServicePort =
            mock(TenantConfigurationServicePort.class);

    private final ShipmentCollectPortImpl shipmentCollectPort = new ShipmentCollectPortImpl(
            new ShipmentCollectDispatcher(deliveryCollectServicePort, deliveryServicePort, processHubServicePort,
                    new ObjectConvertToStringService()),
            supplierServicePort,
            new ShipmentCollectValidationService(new TrackingNumberValidator(),
                    new CollectAssignmentValidator(deliveryServicePort, supplierServicePort,
                            tenantConfigurationServicePort)));

    @BeforeEach
    void setUp() {
        when(supplierServicePort.findCurrentSupplier())
                .thenReturn(Optional.of(new SupplierAssignment(COURIER, VEHICLE_ID)));
        when(deliveryServicePort.findAssignedCourier(any())).thenReturn(Optional.empty());
        when(deliveryCollectServicePort.collect(any())).thenAnswer(invocation -> collected(
                invocation.getArgument(0, DeliveryCollectRequest.class)));
    }

    @Test
    void shouldCollectShipmentWithoutCourier() {
        assertThat(shipmentCollectPort.collect(request(OWN)).details()).containsExactly(collected(OWN));

        verifyRecorded();
    }

    @Test
    void shouldCollectOwnShipmentWithoutConsent() {
        when(deliveryServicePort.findAssignedCourier(OWN)).thenReturn(Optional.of(COURIER));

        assertThat(shipmentCollectPort.collect(request(OWN)).details()).containsExactly(collected(OWN));

        verifyRecorded();
    }

    @Test
    void shouldCollectShipmentOfAnotherCourierWhenTenantAndAssignedCourierAllowIt() {
        when(deliveryServicePort.findAssignedCourier(FOREIGN)).thenReturn(Optional.of(ANOTHER_COURIER));
        when(tenantConfigurationServicePort.allowsCollectingShipmentsOfAnotherCourier()).thenReturn(true);
        when(supplierServicePort.allowsCollectionByAnotherCourier(ANOTHER_COURIER)).thenReturn(true);

        assertThat(shipmentCollectPort.collect(request(FOREIGN)).details()).containsExactly(collected(FOREIGN));

        verifyRecorded();
    }

    @Test
    void shouldRejectShipmentWhenOnlyCollectingCourierGaveConsent() {
        when(deliveryServicePort.findAssignedCourier(FOREIGN)).thenReturn(Optional.of(ANOTHER_COURIER));
        when(tenantConfigurationServicePort.allowsCollectingShipmentsOfAnotherCourier()).thenReturn(true);
        when(supplierServicePort.allowsCollectionByAnotherCourier(COURIER)).thenReturn(true);

        assertThat(shipmentCollectPort.collect(request(FOREIGN)).details()).containsExactly(rejected(FOREIGN));

        verifyNoInteractions(deliveryCollectServicePort);
    }

    @Test
    void shouldRejectShipmentOfAnotherCourierWhenTenantDoesNotAllowIt() {
        when(deliveryServicePort.findAssignedCourier(FOREIGN)).thenReturn(Optional.of(ANOTHER_COURIER));
        when(supplierServicePort.allowsCollectionByAnotherCourier(ANOTHER_COURIER)).thenReturn(true);

        assertThat(shipmentCollectPort.collect(request(FOREIGN)).details()).containsExactly(rejected(FOREIGN));

        verifyNoInteractions(deliveryCollectServicePort);
        verify(deliveryServicePort, never()).collectShipmentDelivery(any());
        verify(processHubServicePort).registerDeliveryCollect(argThat(communication ->
                "Shipment is assigned to another courier".equals(communication.faultDescription())
                        && PROCESS_ID.equals(communication.processId())
                        && communication.request().contains("TRK-002")));
    }

    @Test
    void shouldCollectRemainingShipmentsWhenOneIsAssignedToAnotherCourier() {
        when(deliveryServicePort.findAssignedCourier(OWN)).thenReturn(Optional.of(COURIER));
        when(deliveryServicePort.findAssignedCourier(FOREIGN)).thenReturn(Optional.of(ANOTHER_COURIER));

        assertThat(shipmentCollectPort.collect(request(FOREIGN, OWN)).details())
                .containsExactly(collected(OWN), rejected(FOREIGN));

        verify(deliveryCollectServicePort).collect(request(OWN));
    }

    @Test
    void shouldNotCollectWhenScanningUserIsNotCourier() {
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentCollectPort.collect(request(OWN)))
                .isInstanceOf(InvalidSupplierException.class)
                .hasMessage("Current user is not registered as a courier");

        verifyNoInteractions(deliveryCollectServicePort, deliveryServicePort);
    }

    @Test
    void shouldNotCollectWhenAssignmentCannotBeChecked() {
        final IllegalStateException failure = new IllegalStateException("Database unavailable");
        when(deliveryServicePort.findAssignedCourier(OWN)).thenThrow(failure);

        assertThatThrownBy(() -> shipmentCollectPort.collect(request(OWN))).isSameAs(failure);

        verifyNoInteractions(deliveryCollectServicePort);
    }

    @Test
    void shouldRecordOnlyCollectedShipments() {
        final ShipmentCollectDetail failed = new ShipmentCollectDetail(FOREIGN, null, false, null, "Shipment not found");
        doReturn(new DeliveryCollectResponse(List.of(collected(OWN), failed)))
                .when(deliveryCollectServicePort).collect(any());

        assertThat(shipmentCollectPort.collect(request(OWN, FOREIGN)).details())
                .containsExactly(collected(OWN), failed);

        verifyRecorded();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void shouldRejectOnlyShipmentWithoutTrackingNumber(final String value) {
        final TrackingNumber missing = new TrackingNumber(value);

        assertThat(shipmentCollectPort.collect(request(missing, OWN)).details())
                .containsExactly(collected(OWN), withoutTrackingNumber(missing));
    }

    @Test
    void shouldNotDispatchWhenNoShipmentHasTrackingNumber() {
        final TrackingNumber missing = new TrackingNumber(null);

        assertThat(shipmentCollectPort.collect(request(missing)).details())
                .containsExactly(withoutTrackingNumber(missing));

        verifyNoInteractions(deliveryCollectServicePort, deliveryServicePort, processHubServicePort);
    }

    private void verifyRecorded() {
        verify(deliveryServicePort).collectShipmentDelivery(
                new CollectShipmentDeliveryRequest(SHIPMENT_ID, COURIER, VEHICLE_ID));
    }

    private static DeliveryCollectRequest request(final TrackingNumber... trackingNumbers) {
        return new DeliveryCollectRequest(PROCESS_ID, List.of(trackingNumbers).stream()
                .map(trackingNumber -> new CollectDetail(trackingNumber, CollectType.SCANNED))
                .toList());
    }

    private static DeliveryCollectResponse collected(final DeliveryCollectRequest request) {
        return new DeliveryCollectResponse(request.trackingNumbers().stream()
                .map(CollectDetail::trackingNumber)
                .map(ShipmentCollectPortImplTest::collected)
                .toList());
    }

    private static ShipmentCollectDetail collected(final TrackingNumber trackingNumber) {
        return new ShipmentCollectDetail(trackingNumber, SHIPMENT_ID, true, null, null);
    }

    private static ShipmentCollectDetail rejected(final TrackingNumber trackingNumber) {
        return new ShipmentCollectDetail(trackingNumber, null, false, "ASSIGNED_TO_ANOTHER_COURIER",
                "Shipment is assigned to another courier");
    }

    private static ShipmentCollectDetail withoutTrackingNumber(final TrackingNumber trackingNumber) {
        return new ShipmentCollectDetail(trackingNumber, null, false, "MISSING_TRACKING_NUMBER",
                "Tracking number is required");
    }
}
