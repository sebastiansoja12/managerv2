package com.warehouse.deliveryreturn.domain.vo;

import java.util.UUID;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;

public class ReturnPackageRequest {
    private final UUID id;
    private final ShipmentId shipmentId;
    private final DepartmentCode departmentCode;
    private final SupplierCode supplierCode;
    private final DeliveryStatus deliveryStatus;
    private final Boolean locked;

    public ReturnPackageRequest(final UUID id,
                                final ShipmentId shipmentId,
                                final DepartmentCode departmentCode,
                                final SupplierCode supplierCode,
                                final DeliveryStatus deliveryStatus,
                                final Boolean locked) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
        this.locked = locked;
    }

    public UUID getId() {
        return id;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public Boolean isLocked() {
        return locked;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public static ReturnPackageRequestBuilder builder() {
        return new ReturnPackageRequestBuilder();
    }

    public static class ReturnPackageRequestBuilder {

        private UUID id;
        private ShipmentId shipmentId;
        private DepartmentCode departmentCode;
        private SupplierCode supplierCode;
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

        public ReturnPackageRequestBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public ReturnPackageRequestBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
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
            return new ReturnPackageRequest(id, shipmentId, departmentCode, supplierCode, deliveryStatus, locked);
        }
    }
}
