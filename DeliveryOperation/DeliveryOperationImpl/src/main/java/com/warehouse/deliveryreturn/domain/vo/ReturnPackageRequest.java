package com.warehouse.deliveryreturn.domain.vo;

import java.util.UUID;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;

public class ReturnPackageRequest {
    private final UUID id;
    private final ShipmentId shipmentId;
    private final DepartmentId departmentId;
    private final DeliveryStatus deliveryStatus;
    private final Boolean locked;

    public ReturnPackageRequest(final UUID id,
                                final ShipmentId shipmentId,
                                final DepartmentId departmentId,
                                final DeliveryStatus deliveryStatus,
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

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public Boolean isLocked() {
        return locked;
    }

    public static ReturnPackageRequestBuilder builder() {
        return new ReturnPackageRequestBuilder();
    }

    public static class ReturnPackageRequestBuilder {

        private UUID id;
        private ShipmentId shipmentId;
        private DepartmentId departmentId;
        private DeliveryStatus deliveryStatus;
        private Boolean locked;

        ReturnPackageRequestBuilder() {
        }

        public ReturnPackageRequestBuilder id(final UUID id) {
            this.id = id;
            return this;
        }

        public ReturnPackageRequestBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ReturnPackageRequestBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public ReturnPackageRequestBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public ReturnPackageRequestBuilder locked(final Boolean locked) {
            this.locked = locked;
            return this;
        }

        public ReturnPackageRequest build() {
            return new ReturnPackageRequest(id, shipmentId, departmentId, deliveryStatus, locked);
        }
    }
}
