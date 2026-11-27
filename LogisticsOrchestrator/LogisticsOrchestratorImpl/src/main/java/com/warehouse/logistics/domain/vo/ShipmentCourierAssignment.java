package com.warehouse.logistics.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logistics.domain.exception.ShipmentNotAssignedToCourierException;

import java.util.Objects;

public record ShipmentCourierAssignment(ShipmentId shipmentId,
                                        SupplierId supplierId,
                                        DepartmentId currentDepartmentId,
                                        DepartmentId destinationDepartmentId) {

    public void ensureCanBeSentOutBy(final SupplierId courierId) {
        if (this.supplierId == null || !this.supplierId.equals(courierId)) {
            throw new ShipmentNotAssignedToCourierException("Shipment " + shipmentId.getValue()
                    + " is not assigned to the courier");
        }
        if (this.destinationDepartmentId == null
                || !Objects.equals(this.destinationDepartmentId, this.currentDepartmentId)) {
            throw new ShipmentNotAssignedToCourierException("Shipment " + shipmentId.getValue()
                    + " is not in its destination department");
        }
    }
}
