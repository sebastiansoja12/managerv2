package com.warehouse.logistics.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.domain.vo.ReturnToken;

public record ShipmentReturnItem(TrackingNumber trackingNumber, DepartmentCode departmentCode,
                                 SupplierCode supplierCode, DeliveryStatus deliveryStatus,
                                 ReturnToken returnToken) {

    public boolean hasReturnToken() {
        return returnToken != null && returnToken.value() != null && !returnToken.value().isBlank();
    }
}
