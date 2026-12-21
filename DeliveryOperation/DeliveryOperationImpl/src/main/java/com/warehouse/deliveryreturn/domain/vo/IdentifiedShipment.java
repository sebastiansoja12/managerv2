package com.warehouse.deliveryreturn.domain.vo;

import java.util.Optional;
import java.util.Set;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;

public record IdentifiedShipment(ShipmentId shipmentId, ShipmentStatus status, ShipmentId sourceShipmentId) {

    private static final Set<ShipmentStatus> DRAFT_STATUSES =
            Set.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED);

    public Optional<ReturnShipmentIdentity> returnIdentity() {
        return isReturnDraft()
                ? Optional.of(new ReturnShipmentIdentity(sourceShipmentId, shipmentId))
                : Optional.empty();
    }

    public ShipmentId originalShipmentId() {
        return isReturnDraft() ? sourceShipmentId : shipmentId;
    }

    private boolean isReturnDraft() {
        return sourceShipmentId != null && DRAFT_STATUSES.contains(status);
    }
}
