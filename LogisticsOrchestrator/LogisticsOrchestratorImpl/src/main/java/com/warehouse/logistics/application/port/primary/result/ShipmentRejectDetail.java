package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.domain.vo.RejectReason;

public record ShipmentRejectDetail(TrackingNumber trackingNumber, TrackingNumber newTrackingNumber,
                                   ShipmentId shipmentId, ShipmentId newShipmentId,
                                   SupplierCode supplierCode, DepartmentCode departmentCode,
                                   DeliveryStatus deliveryStatus, RejectReason rejectReason,
                                   boolean success, String errorMessage) {

    public LogisticsRequest toDeliveryAttempt() {
        return LogisticsRequest.builder()
                .shipmentId(shipmentId)
                .newShipmentId(newShipmentId)
                .departmentCode(departmentCode)
                .supplierCode(supplierCode)
                .deliveryStatus(deliveryStatus)
                .rejectReason(rejectReason)
                .processType(ProcessType.REJECT)
                .build();
    }
}
