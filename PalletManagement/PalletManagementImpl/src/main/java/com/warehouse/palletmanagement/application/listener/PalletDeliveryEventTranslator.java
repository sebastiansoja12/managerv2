package com.warehouse.palletmanagement.application.listener;

import java.util.List;

import org.springframework.stereotype.Component;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetDepartmentsChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidationRevertedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.palletmanagement.domain.event.PalletDepartmentsChanged;
import com.warehouse.palletmanagement.domain.event.PalletLoaded;
import com.warehouse.palletmanagement.domain.event.PalletLoadingReverted;
import com.warehouse.palletmanagement.domain.event.PalletUnloaded;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;
import com.warehouse.palletmanagement.domain.vo.PalletDepartmentsChangedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadingRevertedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletUnloadedSnapshot;

@Component
public class PalletDeliveryEventTranslator {

    @IntegrationEventTranslation
    public DeliveryTargetsConsolidatedIntegrationEvent translate(final PalletLoaded event) {
        final PalletLoadedSnapshot pallet = event.getSnapshot();
        return new DeliveryTargetsConsolidatedIntegrationEvent(target(pallet.palletId()),
                new DeliveryRouteDto(pallet.originDepartmentId(), PickupMethod.DEPARTMENT, null,
                        pallet.destinationDepartmentId(), DeliveryMethod.DEPARTMENT, null),
                targets(pallet.shipmentIds()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetsConsolidationRevertedIntegrationEvent translate(final PalletLoadingReverted event) {
        final PalletLoadingRevertedSnapshot pallet = event.getSnapshot();
        return new DeliveryTargetsConsolidationRevertedIntegrationEvent(target(pallet.palletId()),
                DeliveryCancelReason.PALLET_LOADING_REVERTED, targets(pallet.shipmentIds()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetsUnloadedIntegrationEvent translate(final PalletUnloaded event) {
        final PalletUnloadedSnapshot pallet = event.getSnapshot();
        final PalletCourier courier = pallet.courier();
        return new DeliveryTargetsUnloadedIntegrationEvent(target(pallet.palletId()),
                pallet.unloadDepartmentId(), targets(pallet.unloadedShipmentIds()),
                courier == null ? null : courier.supplierId(), courier == null ? null : courier.vehicleId(),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryTargetDepartmentsChangedIntegrationEvent translate(final PalletDepartmentsChanged event) {
        final PalletDepartmentsChangedSnapshot pallet = event.getSnapshot();
        return new DeliveryTargetDepartmentsChangedIntegrationEvent(target(pallet.palletId()),
                pallet.originDepartmentId(), pallet.destinationDepartmentId(), event.getTimestamp());
    }

    private DeliveryTargetDto target(final PalletId palletId) {
        return new DeliveryTargetDto(DeliveryTargetType.PALLET, palletId.value());
    }

    private List<DeliveryTargetDto> targets(final List<ShipmentId> shipmentIds) {
        return shipmentIds.stream()
                .map(shipmentId -> new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString()))
                .toList();
    }
}
