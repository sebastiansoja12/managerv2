package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

public class ReturnPackageRequestDto {
    private ShipmentIdDto shipmentId;
    private DepartmentIdDto departmentId;
    private String deliveryStatus;
    private Boolean locked;

    public ReturnPackageRequestDto(final ShipmentIdDto shipmentId,
                                   final DepartmentIdDto departmentId,
                                   final String deliveryStatus,
                                   final Boolean locked) {
        this.shipmentId = shipmentId;
        this.departmentId = departmentId;
        this.deliveryStatus = deliveryStatus;
        this.locked = locked;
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
