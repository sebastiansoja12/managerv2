package com.warehouse.palletmanagement.application.port.primary;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.palletmanagement.application.port.primary.command.PalletUnloadScanCommand;
import com.warehouse.palletmanagement.application.port.primary.command.UnloadPalletCommand;
import com.warehouse.palletmanagement.application.port.primary.result.PalletUnloadResult;
import com.warehouse.palletmanagement.domain.event.PalletUnloaded;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.palletmanagement.PalletFixture;
import com.warehouse.palletmanagement.application.port.primary.command.PalletScanCommand;
import com.warehouse.palletmanagement.application.port.primary.result.PalletScanResult;
import com.warehouse.palletmanagement.application.port.secondary.PalletHandlingManagerServicePort;
import com.warehouse.palletmanagement.application.port.secondary.PalletTransportRepository;
import com.warehouse.palletmanagement.application.port.secondary.ShipmentServicePort;
import com.warehouse.palletmanagement.application.port.secondary.SupplierServicePort;
import com.warehouse.palletmanagement.application.service.PalletCourierFinder;
import com.warehouse.palletmanagement.application.service.PalletTransportService;
import com.warehouse.palletmanagement.domain.enumeration.PalletLoadBlockReason;
import com.warehouse.palletmanagement.domain.enumeration.PalletScanErrorCode;
import com.warehouse.palletmanagement.domain.enumeration.PalletStatus;
import com.warehouse.palletmanagement.domain.event.PalletLoaded;
import com.warehouse.palletmanagement.domain.event.PalletLoadingReverted;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;
import com.warehouse.palletmanagement.domain.vo.PalletDetails;
import com.warehouse.palletmanagement.domain.exception.PalletRequestRejectedException;
import com.warehouse.palletmanagement.domain.vo.PalletShipment;
import com.warehouse.palletmanagement.domain.vo.ShipmentLoadResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.enumeration.ShipmentStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PalletScanPortImplTest {

    private static final DepartmentId DESTINATION_DEPARTMENT_ID = new DepartmentId(5L);

    private static final PalletScanCommand COMMAND = new PalletScanCommand(PalletFixture.TRACKING_NUMBER);

    private static final SupplierCode COURIER_CODE = new SupplierCode("SUP-01");

    private static final PalletCourier COURIER = new PalletCourier(new SupplierId(3L), new VehicleId(4L));

    private PalletHandlingManagerServicePort palletHandlingManagerServicePort;
    private ShipmentServicePort shipmentServicePort;
    private SupplierServicePort supplierServicePort;
    private DomainEventPublisher domainEventPublisher;
    private TenantContextProvider tenantContextProvider;
    private PlatformTransactionManager transactionManager;
    private PalletScanPortImpl palletScanPort;

    @BeforeEach
    void setUp() {
        this.palletHandlingManagerServicePort = mock(PalletHandlingManagerServicePort.class);
        this.shipmentServicePort = mock(ShipmentServicePort.class);
        this.supplierServicePort = mock(SupplierServicePort.class);
        when(this.supplierServicePort.findActiveCourier(COURIER_CODE)).thenReturn(Optional.of(COURIER));
        this.domainEventPublisher = mock(DomainEventPublisher.class);
        this.tenantContextProvider = mock(TenantContextProvider.class);
        this.transactionManager = mock(PlatformTransactionManager.class);
        this.palletScanPort = new PalletScanPortImpl(this.palletHandlingManagerServicePort, this.shipmentServicePort,
                new PalletTransportService(mock(PalletTransportRepository.class)),
                new PalletCourierFinder(this.supplierServicePort), this.domainEventPublisher,
                this.tenantContextProvider, new TransactionTemplate(this.transactionManager));
    }

    @Test
    void shouldLoadAllShipmentsAndPublishPalletLoadedInTransaction() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.readyPallet(1L, 2L));
        when(this.shipmentServicePort.loadOnPallet(any())).thenAnswer(invocation ->
                ShipmentLoadResult.loaded(invocation.getArgument(0), "SENT"));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        final ArgumentCaptor<PalletLoaded> event = ArgumentCaptor.forClass(PalletLoaded.class);
        final InOrder inOrder = inOrder(this.shipmentServicePort, this.transactionManager, this.domainEventPublisher);
        inOrder.verify(this.shipmentServicePort, times(2)).loadOnPallet(any());
        inOrder.verify(this.transactionManager).getTransaction(any());
        inOrder.verify(this.domainEventPublisher).publish(event.capture());
        inOrder.verify(this.transactionManager).commit(any());
        assertThat(result.success()).isTrue();
        assertThat(result.shipments()).hasSize(2).allMatch(ShipmentLoadResult::loaded);
        assertThat(event.getValue().getSnapshot().palletId()).isEqualTo(PalletFixture.PALLET_ID);
        assertThat(event.getValue().getSnapshot().shipmentIds())
                .containsExactly(new ShipmentId(1L), new ShipmentId(2L));
    }

    @Test
    void shouldNotPublishEventWhenSomeShipmentsFailed() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.readyPallet(1L, 2L));
        when(this.shipmentServicePort.loadOnPallet(new ShipmentId(1L)))
                .thenReturn(ShipmentLoadResult.loaded(new ShipmentId(1L), "SENT"));
        when(this.shipmentServicePort.loadOnPallet(new ShipmentId(2L)))
                .thenReturn(ShipmentLoadResult.failed(new ShipmentId(2L), "Delivered shipment cannot be changed"));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        assertThat(result.success()).isFalse();
        assertThat(result.errorCode()).isEqualTo(PalletScanErrorCode.SHIPMENT_STATUS_UPDATE_FAILED);
        assertThat(result.shipments()).hasSize(2);
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldRejectEmptyPalletWithoutTouchingShipments() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.blockedPallet(PalletStatus.CREATED, PalletLoadBlockReason.EMPTY));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        assertThat(result.success()).isFalse();
        assertThat(result.errorCode()).isEqualTo(PalletScanErrorCode.PALLET_EMPTY);
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldRejectLockedPallet() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.blockedPallet(PalletStatus.READY, PalletLoadBlockReason.LOCKED, 1L));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        assertThat(result.errorCode()).isEqualTo(PalletScanErrorCode.PALLET_LOCKED);
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldHandleRescanOfLoadedPalletWithoutNewEvent() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.loadedPallet(1L));
        when(this.shipmentServicePort.loadOnPallet(new ShipmentId(1L)))
                .thenReturn(ShipmentLoadResult.loaded(new ShipmentId(1L), "SENT"));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        assertThat(result.success()).isTrue();
        assertThat(result.alreadyLoaded()).isTrue();
        verify(this.domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldPropagatePalletNotFound() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenThrow(new PalletRequestRejectedException(404, "PALLET_NOT_FOUND", "Pallet not found"));

        assertThatThrownBy(() -> this.palletScanPort.scan(COMMAND))
                .isInstanceOf(PalletRequestRejectedException.class);
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldRevertPalletAndShipmentsAndPublishPalletLoadingRevertedInTransaction() {
        when(this.palletHandlingManagerServicePort.revertLoading(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.readyPallet(1L, 2L));
        when(this.shipmentServicePort.revertLoadingFromPallet(any())).thenAnswer(invocation ->
                ShipmentLoadResult.loaded(invocation.getArgument(0), "CREATED"));

        final PalletDetails pallet = this.palletScanPort.revertLoading(PalletFixture.PALLET_ID);

        final ArgumentCaptor<PalletLoadingReverted> event = ArgumentCaptor.forClass(PalletLoadingReverted.class);
        final InOrder inOrder = inOrder(this.shipmentServicePort, this.transactionManager, this.domainEventPublisher);
        inOrder.verify(this.shipmentServicePort, times(2)).revertLoadingFromPallet(any());
        inOrder.verify(this.transactionManager).getTransaction(any());
        inOrder.verify(this.domainEventPublisher).publish(event.capture());
        inOrder.verify(this.transactionManager).commit(any());
        verify(this.shipmentServicePort).revertLoadingFromPallet(new ShipmentId(1L));
        verify(this.shipmentServicePort).revertLoadingFromPallet(new ShipmentId(2L));
        assertThat(pallet.palletStatus()).isEqualTo(PalletStatus.READY);
        assertThat(event.getValue().getSnapshot().palletId()).isEqualTo(PalletFixture.PALLET_ID);
        assertThat(event.getValue().getSnapshot().shipmentIds()).containsExactly(new ShipmentId(1L), new ShipmentId(2L));
    }

    @Test
    void shouldNotTouchShipmentsWhenPalletLoadingCannotBeReverted() {
        when(this.palletHandlingManagerServicePort.revertLoading(PalletFixture.PALLET_ID))
                .thenThrow(new PalletRequestRejectedException(409, "PALLET_STATUS_TRANSITION_NOT_ALLOWED", "rejected"));

        assertThatThrownBy(() -> this.palletScanPort.revertLoading(PalletFixture.PALLET_ID))
                .isInstanceOf(PalletRequestRejectedException.class);

        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldUnloadPalletAndShipmentsAndPublishPalletUnloadedInTransaction() {
        when(this.palletHandlingManagerServicePort.getPallet(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.inTransitPallet(DESTINATION_DEPARTMENT_ID, 1L, 2L));
        when(this.palletHandlingManagerServicePort.unload(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.pallet(PalletStatus.DELIVERED, false, null, 1L, 2L));
        when(this.tenantContextProvider.currentContext()).thenReturn(Optional.of(
                new TenantDetails(new TenantId(1L), new UserId(1L), DESTINATION_DEPARTMENT_ID)));
        when(this.shipmentServicePort.unloadFromPallet(any())).thenAnswer(invocation ->
                ShipmentLoadResult.loaded(invocation.getArgument(0), "ACCEPTED"));

        final PalletDetails pallet = this.palletScanPort.unload(new UnloadPalletCommand(PalletFixture.PALLET_ID,
                List.of(new ShipmentId(2L)), COURIER_CODE));

        final ArgumentCaptor<PalletUnloaded> event = ArgumentCaptor.forClass(PalletUnloaded.class);
        final InOrder inOrder = inOrder(this.shipmentServicePort, this.transactionManager, this.domainEventPublisher);
        inOrder.verify(this.shipmentServicePort).unloadFromPallet(any());
        inOrder.verify(this.transactionManager).getTransaction(any());
        inOrder.verify(this.domainEventPublisher).publish(event.capture());
        inOrder.verify(this.transactionManager).commit(any());
        verify(this.shipmentServicePort).unloadFromPallet(new ShipmentId(1L));
        verify(this.shipmentServicePort, never()).unloadFromPallet(new ShipmentId(2L));
        assertThat(pallet.palletStatus()).isEqualTo(PalletStatus.DELIVERED);
        assertThat(event.getValue().getSnapshot().unloadedShipmentIds()).containsExactly(new ShipmentId(1L));
        assertThat(event.getValue().getSnapshot().missingShipmentIds()).containsExactly(new ShipmentId(2L));
        assertThat(event.getValue().getSnapshot().unloadDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(event.getValue().getSnapshot().courier()).isEqualTo(COURIER);
    }

    @Test
    void shouldNotUnloadPalletWhenCourierCodeIsUnknownOrInactive() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.inTransitPallet(DESTINATION_DEPARTMENT_ID, 1L));
        final PalletUnloadScanCommand command =
                new PalletUnloadScanCommand(PalletFixture.TRACKING_NUMBER, new SupplierCode("SUP-X"));

        assertThatThrownBy(() -> this.palletScanPort.unloadScanned(command))
                .isInstanceOfSatisfying(PalletRequestRejectedException.class, exception ->
                        assertThat(exception.getCode()).isEqualTo(ProblemCode.PALLET_COURIER_NOT_FOUND));

        verify(this.palletHandlingManagerServicePort, never()).unload(any());
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldRejectUnloadingOutsideDestinationDepartment() {
        when(this.palletHandlingManagerServicePort.getPallet(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.inTransitPallet(DESTINATION_DEPARTMENT_ID, 1L));
        when(this.tenantContextProvider.currentContext()).thenReturn(Optional.of(
                new TenantDetails(new TenantId(1L), new UserId(1L), new DepartmentId(99L))));

        assertThatThrownBy(() -> this.palletScanPort.unload(
                new UnloadPalletCommand(PalletFixture.PALLET_ID, null, null)))
                .isInstanceOf(PalletRequestRejectedException.class);

        verify(this.palletHandlingManagerServicePort, never()).unload(any());
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldNotPublishEventWhenPalletIsAlreadyUnloaded() {
        when(this.palletHandlingManagerServicePort.getPallet(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.pallet(PalletStatus.DELIVERED, false, null, 1L));

        final PalletDetails pallet = this.palletScanPort.unload(
                new UnloadPalletCommand(PalletFixture.PALLET_ID, null, null));

        assertThat(pallet.palletStatus()).isEqualTo(PalletStatus.DELIVERED);
        verify(this.palletHandlingManagerServicePort, never()).unload(any());
        verifyNoInteractions(this.shipmentServicePort, this.domainEventPublisher);
    }

    @Test
    void shouldUnloadScannedPalletAndReturnShipmentResults() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.inTransitPallet(DESTINATION_DEPARTMENT_ID, 1L));
        when(this.palletHandlingManagerServicePort.unload(PalletFixture.PALLET_ID))
                .thenReturn(PalletFixture.pallet(PalletStatus.DELIVERED, false, null, 1L));
        when(this.shipmentServicePort.unloadFromPallet(new ShipmentId(1L)))
                .thenReturn(ShipmentLoadResult.loaded(new ShipmentId(1L), "ACCEPTED"));

        final PalletUnloadResult result = this.palletScanPort.unloadScanned(
                new PalletUnloadScanCommand(PalletFixture.TRACKING_NUMBER, null));

        assertThat(result.success()).isTrue();
        assertThat(result.alreadyUnloaded()).isFalse();
        assertThat(result.shipments()).extracting(ShipmentLoadResult::shipmentStatus).containsExactly("ACCEPTED");
        verify(this.domainEventPublisher).publish(any(PalletUnloaded.class));
    }

    @Test
    void shouldRejectPalletWithShipmentForDifferentDestinationDepartment() {
        when(this.palletHandlingManagerServicePort.getByTrackingNumber(PalletFixture.TRACKING_NUMBER))
                .thenReturn(PalletFixture.readyPallet(DESTINATION_DEPARTMENT_ID, 1L, 2L));
        when(this.shipmentServicePort.findShipment(new ShipmentId(1L))).thenReturn(Optional.of(new PalletShipment(
                new ShipmentId(1L), ShipmentStatus.ACCEPTED, BigDecimal.ONE, DESTINATION_DEPARTMENT_ID)));
        when(this.shipmentServicePort.findShipment(new ShipmentId(2L))).thenReturn(Optional.of(new PalletShipment(
                new ShipmentId(2L), ShipmentStatus.ACCEPTED, BigDecimal.ONE, new DepartmentId(6L))));

        final PalletScanResult result = this.palletScanPort.scan(COMMAND);

        assertThat(result.success()).isFalse();
        assertThat(result.errorCode()).isEqualTo(PalletScanErrorCode.SHIPMENT_DESTINATION_MISMATCH);
        verify(this.shipmentServicePort, never()).loadOnPallet(any());
        verify(this.domainEventPublisher, never()).publish(any());
    }
}
