package com.warehouse.deliveryreject.domain.model;

import com.warehouse.commonassets.identificator.DeliveryRejectId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;

public class DeliveryRejectFactory {

    public DeliveryReject create(final ShipmentId shipmentId,
                                 final DepartmentId departmentId,
                                 final SupplierId supplierId,
                                 final DeliveryRejectDetails details) {
        return DeliveryReject.issue(DeliveryRejectId.nextId(), shipmentId, departmentId, supplierId, details);
    }
}
