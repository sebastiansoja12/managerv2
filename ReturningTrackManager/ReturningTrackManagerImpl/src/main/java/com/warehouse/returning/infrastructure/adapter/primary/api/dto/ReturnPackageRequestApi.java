package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.returning.domain.vo.DepartmentId;

public record ReturnPackageRequestApi(
        ShipmentIdApi shipmentId,
        ShipmentIdApi returnShipmentId,
        String reason,
        DepartmentId departmentId,
        UserIdApi userId,
        ReasonCodeApi reasonCode
) {
    @Override
    public String toString() {
        return "ReturnPackageRequestApi{" +
                "shipmentId=" + shipmentId +
                ", returnShipmentId=" + returnShipmentId +
                ", reason='" + reason + '\'' +
                ", departmentId=" + departmentId +
                ", userId=" + userId +
                ", reasonCode=" + reasonCode +
                '}';
    }

    public static ReturnPackageRequestApiBuilder builder() {
        return new ReturnPackageRequestApiBuilder();
    }

    public static class ReturnPackageRequestApiBuilder {

        private ShipmentIdApi shipmentId;
        private ShipmentIdApi returnShipmentId;
        private String reason;
        private DepartmentId departmentId;
        private UserIdApi userId;
        private ReasonCodeApi reasonCode;

        ReturnPackageRequestApiBuilder() {
        }

        public ReturnPackageRequestApiBuilder shipmentId(final ShipmentIdApi shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public ReturnPackageRequestApiBuilder returnShipmentId(final ShipmentIdApi returnShipmentId) {
            this.returnShipmentId = returnShipmentId;
            return this;
        }

        public ReturnPackageRequestApiBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        public ReturnPackageRequestApiBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public ReturnPackageRequestApiBuilder userId(final UserIdApi userId) {
            this.userId = userId;
            return this;
        }

        public ReturnPackageRequestApiBuilder reasonCode(final ReasonCodeApi reasonCode) {
            this.reasonCode = reasonCode;
            return this;
        }

        public ReturnPackageRequestApi build() {
            return new ReturnPackageRequestApi(shipmentId, returnShipmentId, reason, departmentId, userId, reasonCode);
        }
    }
}