package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.enumeration.DeliveryType;
import com.warehouse.delivery.domain.enumeration.PickupMethod;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import java.time.LocalDateTime;
import java.util.List;

public class Delivery {
    private DeliveryId deliveryId;
    private DeliveryTarget target;
    private DeliveryType type;
    private List<DeliveryStep> deliverySteps;
    private LocalDateTime createdAt;
    private DeliveryStatus deliveryStatus;
    private DepartmentId originDepartmentId;
    private DepartmentId destinationDepartmentId;
    private PickupMethod pickupMethod;
    private DeliveryMethod method;
    private PickupPointId originPickupPointId;
    private PickupPointId deliveryPickupPointId;
    private DeliveryInstruction instructions;
    private LocalDateTime plannedAt;
    private LocalDateTime deliveredAt;
    private DeliveryId replacedByDeliveryId;
    private DeliveryCollection collectedBy;
    private Long version;


    public LocalDateTime currentTimeAcceptedAtDepartment() {
        return deliverySteps.getLast().attemptedAt();
    }

    public DepartmentId currentDepartmentId() {
        return deliverySteps.getLast().currentDepartmentId();
    }

    public void changeDestinationDepartment(final DepartmentId destinationDepartmentId) {
        this.destinationDepartmentId = destinationDepartmentId;
    }


    public DeliveryCollection collectedBy() {
        return collectedBy;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public LocalDateTime deliveredAt() {
        return deliveredAt;
    }

    public DeliveryId deliveryId() {
        return deliveryId;
    }

    public PickupPointId deliveryPickupPointId() {
        return deliveryPickupPointId;
    }

    public DeliveryStatus deliveryStatus() {
        return deliveryStatus;
    }

    public List<DeliveryStep> deliverySteps() {
        return deliverySteps;
    }

    public DepartmentId destinationDepartmentId() {
        return destinationDepartmentId;
    }

    public DeliveryInstruction instructions() {
        return instructions;
    }

    public DeliveryMethod method() {
        return method;
    }

    public DepartmentId originDepartmentId() {
        return originDepartmentId;
    }

    public PickupPointId originPickupPointId() {
        return originPickupPointId;
    }

    public PickupMethod pickupMethod() {
        return pickupMethod;
    }

    public LocalDateTime plannedAt() {
        return plannedAt;
    }

    public DeliveryId replacedByDeliveryId() {
        return replacedByDeliveryId;
    }

    public DeliveryTarget target() {
        return target;
    }

    public DeliveryType type() {
        return type;
    }

    public Long version() {
        return version;
    }
}
