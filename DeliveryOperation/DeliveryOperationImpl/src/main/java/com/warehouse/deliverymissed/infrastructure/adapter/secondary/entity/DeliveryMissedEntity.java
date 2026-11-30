package com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import com.warehouse.commonassets.enumeration.DeliveryStatus;

import jakarta.persistence.*;

@Entity(name = "deliveryMissed.DeliveryEntity")
@Table(name = "delivery")
public class DeliveryMissedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "shipment_id", nullable = false)
    private Long shipmentId;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    @Column(name = "department_code", nullable = false)
    private String departmentCode;

    @Column(name = "supplier_code", nullable = false)
    private String supplierCode;

    @Column(name = "delivery_status", nullable = false)
    private DeliveryStatus deliveryStatus;

    @Column(name = "token", nullable = false)
    private String token;

    public DeliveryMissedEntity() {
    }

    public DeliveryMissedEntity(final String id,
                                final Long shipmentId,
                                final LocalDateTime created,
                                final String departmentCode,
                                final String supplierCode,
                                final DeliveryStatus deliveryStatus,
                                final String token) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.created = created;
        this.departmentCode = departmentCode;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
        this.token = token;
    }

    public static DeliveryMissedEntityBuilder builder() {
        return new DeliveryMissedEntityBuilder();
    }

    public String getId() {
        return id;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getToken() {
        return token;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setShipmentId(final Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setCreated(final LocalDateTime created) {
        this.created = created;
    }

    public void setDepartmentCode(final String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDeliveryStatus(final DeliveryStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryMissedEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(created, other.created)
                && Objects.equals(departmentCode, other.departmentCode)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(deliveryStatus, other.deliveryStatus)
                && Objects.equals(token, other.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, shipmentId, created, departmentCode, supplierCode, deliveryStatus, token);
    }

    @Override
    public String toString() {
        return "DeliveryMissedEntity(id=" + id
                + ", shipmentId=" + shipmentId
                + ", created=" + created
                + ", departmentCode=" + departmentCode
                + ", supplierCode=" + supplierCode
                + ", deliveryStatus=" + deliveryStatus
                + ", token=" + token + ")";
    }

    public static class DeliveryMissedEntityBuilder {

        private String id;
        private Long shipmentId;
        private LocalDateTime created;
        private String departmentCode;
        private String supplierCode;
        private DeliveryStatus deliveryStatus;
        private String token;

        DeliveryMissedEntityBuilder() {
        }

        public DeliveryMissedEntityBuilder id(final String id) {
            this.id = id;
            return this;
        }

        public DeliveryMissedEntityBuilder shipmentId(final Long shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryMissedEntityBuilder created(final LocalDateTime created) {
            this.created = created;
            return this;
        }

        public DeliveryMissedEntityBuilder departmentCode(final String departmentCode) {
            this.departmentCode = departmentCode;
            return this;
        }

        public DeliveryMissedEntityBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryMissedEntityBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryMissedEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public DeliveryMissedEntity build() {
            return new DeliveryMissedEntity(id, shipmentId, created, departmentCode, supplierCode, deliveryStatus, token);
        }
    }
}
