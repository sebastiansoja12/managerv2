package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

public final class DeliveryPackageRequestDto {
    private final DeliveryDto delivery;
    private final SupplierDto supplier;
    private final ParcelIdDto parcelId;

    public DeliveryPackageRequestDto(final DeliveryDto delivery,
                                     final SupplierDto supplier,
                                     final ParcelIdDto parcelId) {
        this.delivery = delivery;
        this.supplier = supplier;
        this.parcelId = parcelId;
    }

    public DeliveryDto getDelivery() {
        return delivery;
    }

    public SupplierDto getSupplier() {
        return supplier;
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
                && Objects.equals(supplier, other.supplier)
                && Objects.equals(parcelId, other.parcelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(delivery, supplier, parcelId);
    }

    @Override
    public String toString() {
        return "DeliveryPackageRequestDto(delivery=" + delivery
                + ", supplier=" + supplier
                + ", parcelId=" + parcelId + ")";
    }
}
