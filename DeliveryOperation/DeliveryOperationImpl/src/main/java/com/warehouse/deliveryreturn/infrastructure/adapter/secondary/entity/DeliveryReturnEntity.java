package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.entity;

import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.enumeration.Status;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity(name = "deliveryReturn.DeliveryEntity")
@Table(name = "delivery")
public class DeliveryReturnEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "shipment_id", nullable = false)
    private Long parcelId;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    @Column(name = "department_code", nullable = false)
    private String depotCode;

    @Column(name = "supplier_code", nullable = false)
    private String supplierCode;

    @Column(name = "delivery_status", nullable = false)
    private Status deliveryStatus;

    @Column(name = "token")
    private String token;

    public DeliveryReturnEntity() {
    }

    public DeliveryReturnEntity(final String id,
                                final Long parcelId,
                                final LocalDateTime created,
                                final String depotCode,
                                final String supplierCode,
                                final Status deliveryStatus,
                                final String token) {
        this.id = id;
        this.parcelId = parcelId;
        this.created = created;
        this.depotCode = depotCode;
        this.supplierCode = supplierCode;
        this.deliveryStatus = deliveryStatus;
        this.token = token;
    }

    public static DeliveryReturnEntityBuilder builder() {
        return new DeliveryReturnEntityBuilder();
    }

    public String getId() {
        return id;
    }

    public Long getParcelId() {
        return parcelId;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public String getDepotCode() {
        return depotCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public Status getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getToken() {
        return token;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setParcelId(final Long parcelId) {
        this.parcelId = parcelId;
    }

    public void setCreated(final LocalDateTime created) {
        this.created = created;
    }

    public void setDepotCode(final String depotCode) {
        this.depotCode = depotCode;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDeliveryStatus(final Status deliveryStatus) {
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
        if (!(o instanceof DeliveryReturnEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(parcelId, other.parcelId)
                && Objects.equals(created, other.created)
                && Objects.equals(depotCode, other.depotCode)
                && Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(deliveryStatus, other.deliveryStatus)
                && Objects.equals(token, other.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, parcelId, created, depotCode, supplierCode, deliveryStatus, token);
    }

    @Override
    public String toString() {
        return "DeliveryReturnEntity(id=" + id
                + ", parcelId=" + parcelId
                + ", created=" + created
                + ", depotCode=" + depotCode
                + ", supplierCode=" + supplierCode
                + ", deliveryStatus=" + deliveryStatus
                + ", token=" + token + ")";
    }

    public static class DeliveryReturnEntityBuilder {

        private String id;
        private Long parcelId;
        private LocalDateTime created;
        private String depotCode;
        private String supplierCode;
        private Status deliveryStatus;
        private String token;

        DeliveryReturnEntityBuilder() {
        }

        public DeliveryReturnEntityBuilder id(final String id) {
            this.id = id;
            return this;
        }

        public DeliveryReturnEntityBuilder parcelId(final Long parcelId) {
            this.parcelId = parcelId;
            return this;
        }

        public DeliveryReturnEntityBuilder created(final LocalDateTime created) {
            this.created = created;
            return this;
        }

        public DeliveryReturnEntityBuilder depotCode(final String depotCode) {
            this.depotCode = depotCode;
            return this;
        }

        public DeliveryReturnEntityBuilder supplierCode(final String supplierCode) {
            this.supplierCode = supplierCode;
            return this;
        }

        public DeliveryReturnEntityBuilder deliveryStatus(final Status deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryReturnEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public DeliveryReturnEntity build() {
            return new DeliveryReturnEntity(id, parcelId, created, depotCode, supplierCode, deliveryStatus, token);
        }
    }
}
