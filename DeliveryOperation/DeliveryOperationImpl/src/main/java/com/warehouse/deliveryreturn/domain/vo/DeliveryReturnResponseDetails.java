package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.*;

import com.warehouse.commonassets.identificator.TrackingNumber;

public class DeliveryReturnResponseDetails {
    private ProcessId processId;
    private DeliveryId deliveryId;
    private DepartmentCode departmentCode;
    private SupplierCode supplierCode;
    private ShipmentId shipmentId;
    private DeliveryStatus deliveryStatus;
    private ReturnToken returnToken;
    private UpdateStatus updateStatus;
    private String errorMessage;
    private TrackingNumber trackingNumber;
    private ShipmentId newShipmentId;
    private TrackingNumber newTrackingNumber;

    public DeliveryReturnResponseDetails(final ProcessId processId,
                                         final DeliveryId deliveryId,
                                         final DepartmentCode departmentCode,
                                         final SupplierCode supplierCode,
                                         final ShipmentId shipmentId,
                                         final DeliveryStatus deliveryStatus,
                                         final ReturnToken returnToken,
                                         final UpdateStatus updateStatus,
                                         final String errorMessage,
                                         final TrackingNumber trackingNumber,
                                         final ShipmentId newShipmentId,
                                         final TrackingNumber newTrackingNumber) {
        this.processId = processId;
        this.deliveryId = deliveryId;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.shipmentId = shipmentId;
        this.deliveryStatus = deliveryStatus;
        this.returnToken = returnToken;
        this.updateStatus = updateStatus;
        this.errorMessage = errorMessage;
        this.trackingNumber = trackingNumber;
        this.newShipmentId = newShipmentId;
        this.newTrackingNumber = newTrackingNumber;
    }

    public static DeliveryReturnResponseDetails from(final DeliveryReturn deliveryReturn,
                                                     final ShipmentReturnResult returnResult,
                                                     final TrackingNumber trackingNumber) {
        final ProcessId id = deliveryReturn.getProcessId() == null ? null : new ProcessId(deliveryReturn.getProcessId());
        final ShipmentId shipmentIdentificator = new ShipmentId(deliveryReturn.getShipmentId());
        final DeliveryStatus status = DeliveryStatus.valueOf(deliveryReturn.getDeliveryStatus());
        final ReturnToken token = new ReturnToken(deliveryReturn.getToken());
        final DepartmentCode departmentCode = new DepartmentCode(deliveryReturn.getDepartmentCode());
        final SupplierCode supplierCode = new SupplierCode(deliveryReturn.getSupplierCode());
        return new DeliveryReturnResponseDetails(id, null, departmentCode, supplierCode,
                shipmentIdentificator, status, token, returnResult.updateStatus(), returnResult.errorMessage(),
                trackingNumber, returnResult.newShipmentId(), returnResult.newTrackingNumber());
    }

    public static DeliveryReturnResponseDetails wrongReturnToken(final ProcessId processId,
                                                                 final ShipmentId shipmentId,
                                                                 final DepartmentCode departmentCode,
                                                                 final SupplierCode supplierCode,
                                                                 final DeliveryStatus deliveryStatus,
                                                                 final ReturnToken returnToken,
                                                                 final String message,
                                                                 final TrackingNumber trackingNumber) {
        return new DeliveryReturnResponseDetails(
                processId,
                null,
                departmentCode,
                supplierCode,
                shipmentId,
                deliveryStatus,
                returnToken,
                UpdateStatus.NOT_OK,
                message,
                trackingNumber,
                null,
                null
        );
    }

    public ProcessId getProcessId() {
        return processId;
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }

    public ShipmentId getNewShipmentId() {
        return newShipmentId;
    }

    public TrackingNumber getNewTrackingNumber() {
        return newTrackingNumber;
    }

    public TrackingNumber getTrackingNumber() {
        return trackingNumber;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public ReturnToken getReturnToken() {
        return returnToken;
    }

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public UpdateStatus getUpdateStatus() {
        return updateStatus;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static DeliveryReturnResponseDetailsBuilder builder() {
        return new DeliveryReturnResponseDetailsBuilder();
    }

    public static class DeliveryReturnResponseDetailsBuilder {

        private ProcessId processId;
        private DeliveryId deliveryId;
        private DepartmentCode departmentCode;
        private SupplierCode supplierCode;
        private ShipmentId shipmentId;
        private DeliveryStatus deliveryStatus;
        private ReturnToken returnToken;
        private UpdateStatus updateStatus;
        private String errorMessage;
        private TrackingNumber trackingNumber;
        private ShipmentId newShipmentId;
        private TrackingNumber newTrackingNumber;

        DeliveryReturnResponseDetailsBuilder() {
        }

        public DeliveryReturnResponseDetailsBuilder processId(final ProcessId processId) {
            this.processId = processId;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder deliveryId(final DeliveryId deliveryId) {
            this.deliveryId = deliveryId;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder departmentCode(final DepartmentCode departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder supplierCode(final SupplierCode supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder returnToken(final ReturnToken returnToken) {
            this.returnToken = returnToken;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder updateStatus(final UpdateStatus updateStatus) {
            this.updateStatus = updateStatus;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder errorMessage(final String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder trackingNumber(final TrackingNumber trackingNumber) {
            this.trackingNumber = trackingNumber;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder newShipmentId(final ShipmentId newShipmentId) {
            this.newShipmentId = newShipmentId;
            return this;
        }

        public DeliveryReturnResponseDetailsBuilder newTrackingNumber(final TrackingNumber newTrackingNumber) {
            this.newTrackingNumber = newTrackingNumber;
            return this;
        }

        public DeliveryReturnResponseDetails build() {
            return new DeliveryReturnResponseDetails(processId, deliveryId, departmentCode, supplierCode, shipmentId, deliveryStatus, returnToken, updateStatus, errorMessage, trackingNumber, newShipmentId, newTrackingNumber);
        }
    }
}
