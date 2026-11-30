package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.Objects;

public final class DeliveryPackageRequestDto {
    private final DeliveryDto delivery;
    private final ParcelIdDto parcelId;

    public DeliveryPackageRequestDto(final DeliveryDto delivery, final ParcelIdDto parcelId) {
        this.delivery = delivery;
        this.parcelId = parcelId;
    }

    public DeliveryDto getDelivery() {
        return delivery;
    }

    public ParcelIdDto getParcelId() {
        return parcelId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryPackageRequestDto other)) {
            return false;
        }
        return Objects.equals(delivery, other.delivery)
                && Objects.equals(parcelId, other.parcelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(delivery, parcelId);
    }

    @Override
    public String toString() {
        return "DeliveryPackageRequestDto(delivery=" + delivery
                + ", parcelId=" + parcelId + ")";
    }
}
