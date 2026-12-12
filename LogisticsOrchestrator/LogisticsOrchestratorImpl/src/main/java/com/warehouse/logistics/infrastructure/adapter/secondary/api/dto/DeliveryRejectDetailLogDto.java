package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectDetailLogDto {

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "DeliveryStatus")
    private DeliveryStatus deliveryStatus;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "RejectReason")
    private String rejectReason;

    public DeliveryRejectDetailLogDto() {
    }

    public DeliveryRejectDetailLogDto(final ShipmentRejectItem item) {
        this.trackingNumber = item.trackingNumber() == null ? null : item.trackingNumber().value();
        this.deliveryStatus = item.deliveryStatus();
        this.departmentCode = item.departmentCode() == null ? null : item.departmentCode().value();
        this.supplierCode = item.supplierCode() == null ? null : item.supplierCode().value();
        this.rejectReason = item.rejectReason() == null ? null : item.rejectReason().value();
    }
}
