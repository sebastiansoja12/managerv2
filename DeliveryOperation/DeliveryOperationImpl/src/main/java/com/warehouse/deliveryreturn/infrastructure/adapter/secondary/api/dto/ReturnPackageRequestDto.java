package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.UUID;

public class ReturnPackageRequestDto {
    private UUID id;
    private ShipmentIdDto shipmentId;
    private DepartmentIdDto departmentId;
    private String deliveryStatus;
    private Boolean locked;

    public ReturnPackageRequestDto() {
    }

    public ReturnPackageRequestDto(final UUID id,
                                   final ShipmentIdDto shipmentId,
                                   final DepartmentIdDto departmentId,
                                   final String deliveryStatus,
                                   final Boolean locked) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.departmentId = departmentId;
        this.deliveryStatus = deliveryStatus;
        this.locked = locked;
    }

    public UUID getId() {
        return id;
    }

    public ShipmentIdDto getShipmentId() {
        return shipmentId;
    }

    public DepartmentIdDto getDepartmentId() {
        return departmentId;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public Boolean getLocked() {
        return locked;
    }
}
