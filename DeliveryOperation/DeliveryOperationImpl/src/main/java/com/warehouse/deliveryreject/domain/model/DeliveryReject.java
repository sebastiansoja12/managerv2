package com.warehouse.deliveryreject.domain.model;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryRejectId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.domain.vo.RejectReason;

public class DeliveryReject {

    private final DeliveryRejectId deliveryRejectId;
    private final ShipmentId shipmentId;
    private final DepartmentId departmentId;
    private final SupplierId supplierId;
    private final DeliveryStatus deliveryStatus;
    private final RejectReason rejectReason;

    private DeliveryReject(final DeliveryRejectId deliveryRejectId,
                           final ShipmentId shipmentId,
                           final DepartmentId departmentId,
                           final SupplierId supplierId,
                           final DeliveryStatus deliveryStatus,
                           final RejectReason rejectReason) {
        this.deliveryRejectId = deliveryRejectId;
        this.shipmentId = shipmentId;
        this.departmentId = departmentId;
        this.supplierId = supplierId;
        this.deliveryStatus = deliveryStatus;
        this.rejectReason = rejectReason;
    }

    static DeliveryReject issue(final DeliveryRejectId deliveryRejectId,
                                final ShipmentId shipmentId,
                                final DepartmentId departmentId,
                                final SupplierId supplierId,
                                final DeliveryRejectDetails details) {
        details.validateDeliveryStatus();
        return new DeliveryReject(deliveryRejectId, shipmentId, departmentId, supplierId,
                details.deliveryStatus(), details.rejectReason());
    }

    public ShipmentId shipmentId() {
        return shipmentId;
    }

    public DeliveryRejectId deliveryRejectId() {
        return deliveryRejectId;
    }

    public DepartmentId departmentId() {
        return departmentId;
    }

    public SupplierId supplierId() {
        return supplierId;
    }

    public DeliveryStatus deliveryStatus() {
        return deliveryStatus;
    }

    public RejectReason rejectReason() {
        return rejectReason;
    }
}
