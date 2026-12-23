package com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DeliveryRejectId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.model.BelongsToOperator;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "reject_reason")
public class RejectReasonEntity extends BelongsToOperator {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "delivery_reject_id"))
    private DeliveryRejectId deliveryRejectId;

    @Column(name = "reason")
    private String reason;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @Column(name = "recipient")
    private String recipient;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    @Column(name = "delivery_status")
    private String deliveryStatus;

    protected RejectReasonEntity() {
    }

    public RejectReasonEntity(final DeliveryRejectId deliveryRejectId,
                              final String reason,
                              final ShipmentId shipmentId,
                              final String recipient,
                              final DepartmentId departmentId,
                              final SupplierId supplierId,
                              final String deliveryStatus) {
        this.deliveryRejectId = deliveryRejectId;
        this.reason = reason;
        this.shipmentId = shipmentId;
        this.recipient = recipient;
        this.departmentId = departmentId;
        this.supplierId = supplierId;
        this.deliveryStatus = deliveryStatus;
    }

    public DeliveryRejectId getDeliveryRejectId() {
        return deliveryRejectId;
    }

    public String getReason() {
        return reason;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public String getRecipient() {
        return recipient;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }
}
