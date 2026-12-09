package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.ReturnToken;

public record ShipmentReturnDetail(TrackingNumber trackingNumber, TrackingNumber newTrackingNumber,
                                   ShipmentId shipmentId, ShipmentId newShipmentId,
                                   SupplierCode supplierCode, DepartmentCode departmentCode,
                                   DeliveryStatus deliveryStatus, ReturnToken returnToken,
                                   UpdateStatus updateStatus, String errorMessage) {

    public boolean success() {
        return (errorMessage == null || errorMessage.isBlank())
                && updateStatus != UpdateStatus.NOT_OK
                && updateStatus != UpdateStatus.ERROR;
    }

    public LogisticsRequest toDeliveryAttempt() {
        return LogisticsRequest.builder()
                .shipmentId(shipmentId)
                .newShipmentId(newShipmentId)
                .departmentCode(departmentCode)
                .supplierCode(supplierCode)
                .deliveryStatus(deliveryStatus)
                .returnToken(returnToken)
                .processType(ProcessType.RETURN)
                .build();
    }
}
