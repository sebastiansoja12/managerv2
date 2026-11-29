package com.warehouse.terminal.model;

import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryRejectDetail")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectDetail {

    @XmlElement(name = "ShipmentID")
    private Long shipmentId;

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "DeliveryStatus")
    private String deliveryStatus;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "RejectReason")
    private String rejectReason;

    public DeliveryRejectDetail() {
    }

    public DeliveryRejectDetail(final Long shipmentId,
                                final String supplierCode,
                                final String deliveryStatus,
                                final String departmentCode,
                                final String rejectReason) {
        this.shipmentId = shipmentId;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
        this.departmentCode = departmentCode;
        this.rejectReason = rejectReason;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setShipmentId(final Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDeliveryStatus(final String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryRejectDetail other)) {
            return false;
        }
        return Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(deliveryStatus, other.deliveryStatus)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(rejectReason, other.rejectReason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shipmentId, supplierCode, deliveryStatus, departmentCode, rejectReason);
    }

    @Override
    public String toString() {
        return "DeliveryRejectDetail(shipmentId=" + shipmentId
                + ", supplierCode=" + supplierCode
                + ", deliveryStatus=" + deliveryStatus
                + ", departmentCode=" + departmentCode
                + ", rejectReason=" + rejectReason + ")";
    }
}
