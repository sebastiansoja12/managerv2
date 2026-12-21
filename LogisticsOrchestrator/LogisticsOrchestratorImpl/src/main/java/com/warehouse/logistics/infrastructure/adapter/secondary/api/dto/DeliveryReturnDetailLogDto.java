package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnDetailLogDto {

    @XmlElement(name = "TrackingNumber")
    private String trackingNumber;

    @XmlElement(name = "DeliveryStatus")
    private DeliveryStatus deliveryStatus;

    @XmlElement(name = "DepartmentCode")
    private String departmentCode;

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    public DeliveryReturnDetailLogDto() {
    }

    public DeliveryReturnDetailLogDto(final ShipmentReturnItem item) {
        this.trackingNumber = item.trackingNumber() == null ? null : item.trackingNumber().value();
        this.deliveryStatus = item.deliveryStatus();
        this.departmentCode = item.departmentCode() == null ? null : item.departmentCode().value();
        this.supplierCode = item.supplierCode() == null ? null : item.supplierCode().value();
    }
}
