package com.warehouse.terminal.model;

import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryMissedDetail")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryMissedDetail {

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "DeliveryStatus")
    private String deliveryStatus;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    public DeliveryMissedDetail() {
    }

    public DeliveryMissedDetail(final String trackingNumber,
                                final String deliveryStatus,
                                final String departmentCode,
                                final String supplierCode) {
        this.trackingNumber = trackingNumber;
        this.deliveryStatus = deliveryStatus;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public void setTrackingNumber(final String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public void setDeliveryStatus(final String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryMissedDetail other)) {
            return false;
        }
        return Objects.equals(trackingNumber, other.trackingNumber)
                && Objects.equals(deliveryStatus, other.deliveryStatus)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(supplierCode, other.supplierCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackingNumber, deliveryStatus, departmentCode, supplierCode);
    }

    @Override
    public String toString() {
        return "DeliveryMissedDetail(trackingNumber=" + trackingNumber
                + ", deliveryStatus=" + deliveryStatus
                + ", departmentCode=" + departmentCode
                + ", supplierCode=" + supplierCode + ")";
    }
}
