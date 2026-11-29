package com.warehouse.deliverymissed.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;

public final class DeliveryMissedInformation {
    private final ShipmentId shipmentId;
    private final SupplierCode supplierCode;
    private final DepartmentCode departmentCode;
    private final DeliveryStatus deliveryStatus;

    public DeliveryMissedInformation(final ShipmentId shipmentId,
                                     final SupplierCode supplierCode,
                                     final DepartmentCode departmentCode,
                                     final DeliveryStatus deliveryStatus) {
        this.shipmentId = shipmentId;
        this.supplierCode = supplierCode;
        this.departmentCode = departmentCode;
        this.deliveryStatus = deliveryStatus;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public static DeliveryMissedInformationBuilder builder() {
        return new DeliveryMissedInformationBuilder();
    }

    public static class DeliveryMissedInformationBuilder {

        private ShipmentId shipmentId;
        private SupplierCode supplierCode;
        private DepartmentCode departmentCode;
        private DeliveryStatus deliveryStatus;

        DeliveryMissedInformationBuilder() {
        }

        public DeliveryMissedInformationBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryMissedInformationBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryMissedInformationBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryMissedInformationBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryMissedInformation build() {
            return new DeliveryMissedInformation(shipmentId, supplierCode, departmentCode, deliveryStatus);
        }
    }
}
