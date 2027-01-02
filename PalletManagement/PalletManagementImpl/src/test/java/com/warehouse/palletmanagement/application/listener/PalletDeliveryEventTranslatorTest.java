package com.warehouse.palletmanagement.application.listener;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetDepartmentsChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidationRevertedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.palletmanagement.PalletFixture;
import com.warehouse.palletmanagement.domain.event.PalletDepartmentsChanged;
import com.warehouse.palletmanagement.domain.event.PalletLoaded;
import com.warehouse.palletmanagement.domain.event.PalletLoadingReverted;
import com.warehouse.palletmanagement.domain.event.PalletUnloaded;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;
import com.warehouse.palletmanagement.domain.vo.PalletDepartmentsChangedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadingRevertedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletUnloadedSnapshot;

class PalletDeliveryEventTranslatorTest {

    private static final DeliveryTargetDto PALLET =
            new DeliveryTargetDto(DeliveryTargetType.PALLET, PalletFixture.PALLET_ID.value());
    private static final DeliveryTargetDto FIRST = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");
    private static final DeliveryTargetDto SECOND = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "11");
    private static final List<ShipmentId> SHIPMENTS = List.of(new ShipmentId(10L), new ShipmentId(11L));
    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);
    private static final PalletCourier COURIER = new PalletCourier(new SupplierId(3L), new VehicleId(4L));
    private static final Instant NOW = Instant.parse("2026-12-29T10:00:00Z");

    private final PalletDeliveryEventTranslator translator = new PalletDeliveryEventTranslator();

    @Test
    void shouldRequestConsolidationOfLoadedShipments() {
        final DeliveryTargetsConsolidatedIntegrationEvent request = translator.translate(new PalletLoaded(
                new PalletLoadedSnapshot(PalletFixture.PALLET_ID, PalletFixture.TRACKING_NUMBER, SHIPMENTS, ORIGIN,
                        DESTINATION), NOW));

        assertThat(request.target()).isEqualTo(PALLET);
        assertThat(request.route()).isEqualTo(new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null,
                DESTINATION, DeliveryMethod.DEPARTMENT, null));
        assertThat(request.consolidatedTargets()).containsExactly(FIRST, SECOND);
        assertThat(request.reportedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldRequestCancellationOfConsolidationWhenLoadingIsReverted() {
        final DeliveryTargetsConsolidationRevertedIntegrationEvent request = translator.translate(
                new PalletLoadingReverted(new PalletLoadingRevertedSnapshot(PalletFixture.PALLET_ID,
                        PalletFixture.TRACKING_NUMBER, SHIPMENTS), NOW));

        assertThat(request.target()).isEqualTo(PALLET);
        assertThat(request.reason()).isEqualTo(DeliveryCancelReason.PALLET_LOADING_REVERTED);
        assertThat(request.resumedTargets()).containsExactly(FIRST, SECOND);
    }

    @Test
    void shouldRequestCompletionOnlyForUnloadedShipments() {
        final DeliveryTargetsUnloadedIntegrationEvent request = translator.translate(
                new PalletUnloaded(new PalletUnloadedSnapshot(PalletFixture.PALLET_ID, PalletFixture.TRACKING_NUMBER,
                        List.of(new ShipmentId(10L)), List.of(new ShipmentId(11L)), DESTINATION, COURIER), NOW));

        assertThat(request.target()).isEqualTo(PALLET);
        assertThat(request.completionDepartmentId()).isEqualTo(DESTINATION);
        assertThat(request.resumedTargets()).containsExactly(FIRST);
        assertThat(request.supplierId()).isEqualTo(COURIER.supplierId());
        assertThat(request.vehicleId()).isEqualTo(COURIER.vehicleId());
    }

    @Test
    void shouldRequestCompletionWithoutCourierOfPalletFromAnotherDepartment() {
        final DeliveryTargetsUnloadedIntegrationEvent request = translator.translate(
                new PalletUnloaded(new PalletUnloadedSnapshot(PalletFixture.PALLET_ID, PalletFixture.TRACKING_NUMBER,
                        SHIPMENTS, List.of(), DESTINATION, null), NOW));

        assertThat(request.supplierId()).isNull();
        assertThat(request.vehicleId()).isNull();
    }

    @Test
    void shouldRequestDepartmentsChange() {
        final DeliveryTargetDepartmentsChangedIntegrationEvent request = translator.translate(
                new PalletDepartmentsChanged(new PalletDepartmentsChangedSnapshot(PalletFixture.PALLET_ID,
                        PalletFixture.TRACKING_NUMBER, ORIGIN, DESTINATION), NOW));

        assertThat(request.target()).isEqualTo(PALLET);
        assertThat(request.originDepartmentId()).isEqualTo(ORIGIN);
        assertThat(request.destinationDepartmentId()).isEqualTo(DESTINATION);
    }
}
