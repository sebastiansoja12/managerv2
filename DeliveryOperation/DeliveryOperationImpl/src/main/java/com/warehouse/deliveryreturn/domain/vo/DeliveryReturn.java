package com.warehouse.deliveryreturn.domain.vo;

import java.util.UUID;

public class DeliveryReturn {
    private final UUID processId;
    private final Long shipmentId;
    private final String departmentCode;
    private final String supplierCode;
    private final String deliveryStatus;
    private final String token;

    public DeliveryReturn(final UUID processId,
                          final Long shipmentId,
                          final String departmentCode,
                          final String supplierCode,
                          final String deliveryStatus,
                          final String token) {
        this.processId = processId;
        this.shipmentId = shipmentId;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
        this.token = token;
    }

    public UUID getProcessId() {
        return processId;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getToken() {
        return token;
    }

    public static DeliveryReturnBuilder builder() {
        return new DeliveryReturnBuilder();
    }

    public static class DeliveryReturnBuilder {

        private UUID processId;
        private Long shipmentId;
        private String departmentCode;
        private String supplierCode;
        private String deliveryStatus;
        private String token;

        DeliveryReturnBuilder() {
        }

        public DeliveryReturnBuilder processId(final UUID processId) {
            this.processId = processId;
            return this;
        }

        public DeliveryReturnBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryReturnBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryReturnBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryReturnBuilder deliveryStatus(final String deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryReturnBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public DeliveryReturn build() {
            return new DeliveryReturn(processId, shipmentId, departmentCode, supplierCode, deliveryStatus, token);
        }
    }
}
