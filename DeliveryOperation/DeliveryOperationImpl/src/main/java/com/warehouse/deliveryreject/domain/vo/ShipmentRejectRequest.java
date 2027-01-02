package com.warehouse.deliveryreject.domain.vo;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;

public record ShipmentRejectRequest(ShipmentId shipmentId, ProcessType processType, RejectReason rejectReason) {

    public static ShipmentRejectRequest from(final DeliveryReject deliveryReject) {
        return new ShipmentRejectRequest(deliveryReject.shipmentId(), ProcessType.REJECT,
                deliveryReject.rejectReason());
    }
}
