package com.warehouse.terminal.model;

import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryMissedResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryMissedResponse {

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "ShipmentID")
    private Long shipmentId;

    @XmlElement(name = "DeliveryID")
    private String deliveryId;

    public DeliveryMissedResponse() {
    }

    public DeliveryMissedResponse(final String supplierCode,
                                  final Long shipmentId,
                                  final String deliveryId) {
        this.supplierCode = supplierCode;
        this.shipmentId = shipmentId;
        this.deliveryId = deliveryId;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public String getDeliveryId() {
        return deliveryId;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setShipmentId(final Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setDeliveryId(final String deliveryId) {
        this.deliveryId = deliveryId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryMissedResponse other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(deliveryId, other.deliveryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode, shipmentId, deliveryId);
    }

    @Override
    public String toString() {
        return "DeliveryMissedResponse(supplierCode=" + supplierCode
                + ", shipmentId=" + shipmentId
                + ", deliveryId=" + deliveryId + ")";
    }
}
