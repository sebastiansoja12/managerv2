package com.warehouse.deliveryreject.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.domain.exception.WrongDeliveryStatusException;

public record DeliveryRejectDetails(TrackingNumber trackingNumber,
                                    SupplierCode supplierCode,
                                    DeliveryStatus deliveryStatus,
                                    RejectReason rejectReason) {

    public void validateDeliveryStatus() {
        if (deliveryStatus != DeliveryStatus.REJECTED) {
            throw new WrongDeliveryStatusException(500, "Wrong delivery status");
        }
    }
}
