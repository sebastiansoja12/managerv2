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
import com.warehouse.delivery.api.event.DeliveryConsolidationCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationCompletionRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryConsolidationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDepartmentsChangeRequestedIntegrationEvent;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.palletmanagement.domain.event.PalletDepartmentsChanged;
import com.warehouse.palletmanagement.domain.event.PalletLoaded;
import com.warehouse.palletmanagement.domain.event.PalletLoadingReverted;
import com.warehouse.palletmanagement.domain.event.PalletUnloaded;
import com.warehouse.palletmanagement.domain.vo.PalletDepartmentsChangedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletLoadingRevertedSnapshot;
import com.warehouse.palletmanagement.domain.vo.PalletUnloadedSnapshot;

@Component
public class PalletDeliveryRequestTranslator {

    @IntegrationEventTranslation
    public DeliveryConsolidationRequestedIntegrationEvent translate(final PalletLoaded event) {
        final PalletLoadedSnapshot pallet = event.getSnapshot();
        return new DeliveryConsolidationRequestedIntegrationEvent(target(pallet.palletId()),
                new DeliveryRouteDto(pallet.originDepartmentId(), PickupMethod.DEPARTMENT, null,
                        pallet.destinationDepartmentId(), DeliveryMethod.DEPARTMENT, null),
                targets(pallet.shipmentIds()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryConsolidationCancellationRequestedIntegrationEvent translate(final PalletLoadingReverted event) {
        final PalletLoadingRevertedSnapshot pallet = event.getSnapshot();
        return new DeliveryConsolidationCancellationRequestedIntegrationEvent(target(pallet.palletId()),
                DeliveryCancelReason.PALLET_LOADING_REVERTED, targets(pallet.shipmentIds()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryConsolidationCompletionRequestedIntegrationEvent translate(final PalletUnloaded event) {
        final PalletUnloadedSnapshot pallet = event.getSnapshot();
        return new DeliveryConsolidationCompletionRequestedIntegrationEvent(target(pallet.palletId()),
                pallet.unloadDepartmentId(), targets(pallet.unloadedShipmentIds()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryDepartmentsChangeRequestedIntegrationEvent translate(final PalletDepartmentsChanged event) {
        final PalletDepartmentsChangedSnapshot pallet = event.getSnapshot();
        return new DeliveryDepartmentsChangeRequestedIntegrationEvent(target(pallet.palletId()),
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
