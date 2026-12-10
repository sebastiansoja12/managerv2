package com.warehouse.deliveryreturn.domain.model;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.exception.WrongDeliveryStatusException;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

public class DeliveryReturnDetails {
    private TrackingNumber trackingNumber;
    private ShipmentId shipmentId;
    private ShipmentId returnShipmentId;
    private DeliveryStatus deliveryStatus;
    private DepartmentCode departmentCode;
    private SupplierCode supplierCode;
    private ReturnToken returnToken;

    public DeliveryReturnDetails(final TrackingNumber trackingNumber,
                                 final ShipmentId shipmentId,
                                 final ShipmentId returnShipmentId,
                                 final DeliveryStatus deliveryStatus,
                                 final DepartmentCode departmentCode,
                                 final SupplierCode supplierCode,
                                 final ReturnToken returnToken) {
        this.trackingNumber = trackingNumber;
        this.shipmentId = shipmentId;
        this.returnShipmentId = returnShipmentId;
        this.deliveryStatus = deliveryStatus;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.returnToken = returnToken;
    }

    public TrackingNumber getTrackingNumber() {
        return trackingNumber;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public ShipmentId getReturnShipmentId() {
        return returnShipmentId;
    }

    public void identify(final ReturnShipmentIdentity identity) {
        this.shipmentId = identity.shipmentId();
        this.returnShipmentId = identity.returnShipmentId();
    }

    public void setShipmentId(final ShipmentId shipmentId) {
        this.shipmentId = shipmentId;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(final DeliveryStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public ReturnToken getReturnToken() {
        return returnToken;
    }

    public void setReturnToken(final ReturnToken returnToken) {
        this.returnToken = returnToken;
    }

    public void setSupplierCode(final SupplierCode supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void validateDeliveryStatus() {
        if (!DeliveryStatus.RETURN.equals(deliveryStatus)) {
            throw new WrongDeliveryStatusException(500, "Wrong delivery status");
        }
    }

    public DeliveryReturnDetails updateDeliveryStatus() {
        return DeliveryReturnDetails.builder()
                .deliveryStatus(DeliveryStatus.RETURN)
                .trackingNumber(trackingNumber)
                .shipmentId(shipmentId)
                .returnShipmentId(returnShipmentId)
                .supplierCode(supplierCode)
                .departmentCode(departmentCode)
                .returnToken(returnToken)
                .build();
    }

    public static DeliveryReturnDetailsBuilder builder() {
        return new DeliveryReturnDetailsBuilder();
    }

    public static class DeliveryReturnDetailsBuilder {

        private TrackingNumber trackingNumber;
        private ShipmentId shipmentId;
        private ShipmentId returnShipmentId;
        private DeliveryStatus deliveryStatus;
        private DepartmentCode departmentCode;
        private SupplierCode supplierCode;
        private ReturnToken returnToken;

        DeliveryReturnDetailsBuilder() {
        }

        public DeliveryReturnDetailsBuilder trackingNumber(final TrackingNumber trackingNumber) {
            this.trackingNumber = trackingNumber;
            return this;
        }

        public DeliveryReturnDetailsBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryReturnDetailsBuilder returnShipmentId(final ShipmentId returnShipmentId) {
            this.returnShipmentId = returnShipmentId;
            return this;
        }

        public DeliveryReturnDetailsBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryReturnDetailsBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryReturnDetailsBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryReturnDetailsBuilder returnToken(final ReturnToken returnToken) {
            this.returnToken = returnToken;
            return this;
        }

        public DeliveryReturnDetails build() {
            return new DeliveryReturnDetails(trackingNumber, shipmentId, returnShipmentId, deliveryStatus, departmentCode,
                    supplierCode, returnToken);
        }
    }
}
