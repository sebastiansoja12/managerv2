package com.warehouse.deliverymissed.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.DeliveryMissedEntity;

public final class DeliveryMissed {
    private final String deliveryId;
    private final ShipmentId shipmentId;
    private final DepartmentCode departmentCode;
    private final SupplierCode supplierCode;
    private final DeliveryStatus deliveryStatus;

    public DeliveryMissed(final String deliveryId,
                          final ShipmentId shipmentId,
                          final DepartmentCode departmentCode,
                          final SupplierCode supplierCode,
                          final DeliveryStatus deliveryStatus) {
        this.deliveryId = deliveryId;
        this.shipmentId = shipmentId;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
    }

    public static DeliveryMissed from(final DeliveryMissedEntity deliveryMissedEntity) {
        return new DeliveryMissed(deliveryMissedEntity.getId(), new ShipmentId(deliveryMissedEntity.getShipmentId()),
                new DepartmentCode(deliveryMissedEntity.getDepartmentCode()),
                new SupplierCode(deliveryMissedEntity.getSupplierCode()),
                deliveryMissedEntity.getDeliveryStatus());
    }

    public String getDeliveryId() {
        return deliveryId;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public static DeliveryMissedBuilder builder() {
        return new DeliveryMissedBuilder();
    }

    public static class DeliveryMissedBuilder {

        private String deliveryId;
        private ShipmentId shipmentId;
        private DepartmentCode departmentCode;
        private SupplierCode supplierCode;
        private DeliveryStatus deliveryStatus;

        DeliveryMissedBuilder() {
        }

        public DeliveryMissedBuilder deliveryId(final String deliveryId) {
            this.deliveryId = deliveryId;
            return this;
        }

        public DeliveryMissedBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryMissedBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryMissedBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryMissedBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryMissed build() {
            return new DeliveryMissed(deliveryId, shipmentId, departmentCode, supplierCode, deliveryStatus);
        }
    }
}
