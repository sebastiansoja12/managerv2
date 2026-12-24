package com.warehouse.returning.infrastructure.adapter.secondary.entity;

import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.enumeration.Status;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.DepartmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.TenantId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.ReturnId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.UserId;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "returning_return_read_model")
public class ReturnReadModelEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "return_id"))
    private ReturnId returnId;

    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    @AttributeOverride(name = "value", column = @Column(name = "return_shipment_id"))
    private ShipmentId returnShipmentId;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "return_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status returnStatus;

    @AttributeOverride(name = "value", column = @Column(name = "return_token"))
    private ReturnToken returnToken;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "assigned_department_id"))
    private DepartmentId assignedDepartmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "returned_department_id"))
    private DepartmentId returnedDepartmentId;

    @AttributeOverride(name = "value", column = @Column(name = "assigned_to"))
    private UserId assignedTo;

    @AttributeOverride(name = "value", column = @Column(name = "processed_by"))
    private UserId processedBy;

    @Column(name = "reason_code")
    @Enumerated(EnumType.STRING)
    private ReasonCode reasonCode;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "tenant_id"))
    private TenantId tenantId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ReturnReadModelEntity() {

    }

    public ReturnReadModelEntity(final ReturnId returnId,
                                 final ShipmentId shipmentId,
                                 final ShipmentId returnShipmentId,
                                 final String reason,
                                 final Status returnStatus,
                                 final ReturnToken returnToken,
                                 final DepartmentId assignedDepartmentId,
                                 final DepartmentId returnedDepartmentId,
                                 final UserId assignedTo,
                                 final UserId processedBy,
                                 final ReasonCode reasonCode,
                                 final TenantId tenantId,
                                 final Instant createdAt,
                                 final Instant updatedAt) {
        this.returnId = returnId;
        this.shipmentId = shipmentId;
        this.returnShipmentId = returnShipmentId;
        this.reason = reason;
        this.returnStatus = returnStatus;
        this.returnToken = returnToken;
        this.assignedDepartmentId = assignedDepartmentId;
        this.returnedDepartmentId = returnedDepartmentId;
        this.assignedTo = assignedTo;
        this.processedBy = processedBy;
        this.reasonCode = reasonCode;
        this.tenantId = tenantId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public ReturnId getReturnId() {
        return returnId;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public ShipmentId getReturnShipmentId() {
        return returnShipmentId;
    }

    public String getReason() {
        return reason;
    }

    public Status getReturnStatus() {
        return returnStatus;
    }

    public ReturnToken getReturnToken() {
        return returnToken;
    }

    public DepartmentId getAssignedDepartmentId() {
        return assignedDepartmentId;
    }

    public DepartmentId getReturnedDepartmentId() {
        return returnedDepartmentId;
    }

    public UserId getAssignedTo() {
        return assignedTo;
    }

    public UserId getProcessedBy() {
        return processedBy;
    }

    public ReasonCode getReasonCode() {
        return reasonCode;
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
