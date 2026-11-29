package com.warehouse.terminal.model;

import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryRejectResponseDetail")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectResponseDetail {

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "NewTrackingNumber")
    private String newTrackingNumber;

    @XmlElement(name = "DeliveryStatus")
    private String deliveryStatus;

    @XmlElement(name = "RejectReason")
    private String rejectReason;

    public DeliveryRejectResponseDetail() {
    }

    public DeliveryRejectResponseDetail(final String supplierCode,
                                        final String departmentCode,
                                        final String trackingNumber,
                                        final String newTrackingNumber,
                                        final String deliveryStatus,
                                        final String rejectReason) {
        this.supplierCode = supplierCode;
        this.departmentCode = departmentCode;
        this.trackingNumber = trackingNumber;
        this.newTrackingNumber = newTrackingNumber;
        this.deliveryStatus = deliveryStatus;
        this.rejectReason = rejectReason;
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

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getRejectReason() {
        return rejectReason;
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

    public void setDeliveryStatus(final String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryRejectResponseDetail other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(trackingNumber, other.trackingNumber)
                && Objects.equals(newTrackingNumber, other.newTrackingNumber)
                && Objects.equals(deliveryStatus, other.deliveryStatus)
                && Objects.equals(rejectReason, other.rejectReason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode, departmentCode, trackingNumber, newTrackingNumber, deliveryStatus, rejectReason);
    }

    @Override
    public String toString() {
        return "DeliveryRejectResponseDetail(supplierCode=" + supplierCode
                + ", departmentCode=" + departmentCode
                + ", trackingNumber=" + trackingNumber
                + ", newTrackingNumber=" + newTrackingNumber
                + ", deliveryStatus=" + deliveryStatus
                + ", rejectReason=" + rejectReason + ")";
    }
}
