package com.warehouse.terminal.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryReturnResponseDetail")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnResponseDetail {

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "NewTrackingNumber")
    private String newTrackingNumber;

    @XmlElement(name = "ReturnToken")
    private String returnToken;

    @XmlElement(name = "UpdateStatus")
    private String updateStatus;

    @XmlElement(name = "DeliveryStatus")
    private String deliveryStatus;

    @XmlElement(name = "DeliveryID")
    private String deliveryID;

    @XmlElement(name = "ErrorMessage")
    private String errorMessage;

    public DeliveryReturnResponseDetail() {
    }

    public DeliveryReturnResponseDetail(final String supplierCode,
                                        final String departmentCode,
                                        final String trackingNumber,
                                        final String newTrackingNumber,
                                        final String returnToken,
                                        final String updateStatus,
                                        final String deliveryStatus,
                                        final String deliveryID,
                                        final String errorMessage) {
        this.supplierCode = supplierCode;
        this.departmentCode = departmentCode;
        this.trackingNumber = trackingNumber;
        this.newTrackingNumber = newTrackingNumber;
        this.returnToken = returnToken;
        this.updateStatus = updateStatus;
        this.deliveryStatus = deliveryStatus;
        this.deliveryID = deliveryID;
        this.errorMessage = errorMessage;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getNewTrackingNumber() {
        return newTrackingNumber;
    }

    public String getReturnToken() {
        return returnToken;
    }

    public String getUpdateStatus() {
        return updateStatus;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getDeliveryID() {
        return deliveryID;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setTrackingNumber(final String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public void setNewTrackingNumber(final String newTrackingNumber) {
        this.newTrackingNumber = newTrackingNumber;
    }

    public void setReturnToken(final String returnToken) {
        this.returnToken = returnToken;
    }

    public void setUpdateStatus(final String updateStatus) {
        this.updateStatus = updateStatus;
    }

    public void setDeliveryStatus(final String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setDeliveryID(final String deliveryID) {
        this.deliveryID = deliveryID;
    }

    public void setErrorMessage(final String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
