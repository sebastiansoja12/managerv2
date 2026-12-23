package com.warehouse.deliveryreject.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryRejectId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record DeliveryRejectResponseDetails(DeliveryRejectId deliveryRejectId,
                                            ShipmentId shipmentId,
                                            ShipmentId newShipmentId,
                                            SupplierCode supplierCode,
                                            DepartmentCode departmentCode,
                                            RejectReason rejectReason,
                                            DeliveryStatus deliveryStatus,
                                            Boolean success,
                                            String errorMessage,
                                            TrackingNumber trackingNumber,
                                            TrackingNumber newTrackingNumber) {
}
