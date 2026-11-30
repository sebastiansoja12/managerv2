package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.Objects;
import java.util.UUID;

public final class SupplierSignatureDto {
    private final UUID deliveryId;
    private final Long parcelId;
    private final String token;

    public SupplierSignatureDto(final UUID deliveryId,
                                final Long parcelId,
                                final String token) {
        this.deliveryId = deliveryId;
        this.parcelId = parcelId;
        this.token = token;
    }

    public UUID getDeliveryId() {
        return deliveryId;
    }

    public Long getParcelId() {
        return parcelId;
    }

    public String getToken() {
        return token;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierSignatureDto other)) {
            return false;
        }
        return Objects.equals(deliveryId, other.deliveryId)
                && Objects.equals(parcelId, other.parcelId)
                && Objects.equals(token, other.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryId, parcelId, token);
    }

    @Override
    public String toString() {
        return "SupplierSignatureDto(deliveryId=" + deliveryId
                + ", parcelId=" + parcelId
                + ", token=" + token + ")";
    }
}
