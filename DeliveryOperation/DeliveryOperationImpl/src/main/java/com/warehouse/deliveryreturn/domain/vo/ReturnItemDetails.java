package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ReturnItemDetails(TrackingNumber trackingNumber,
                                DeliveryStatus deliveryStatus,
                                ReturnCourier courier,
                                ReturnToken returnToken) {
}
