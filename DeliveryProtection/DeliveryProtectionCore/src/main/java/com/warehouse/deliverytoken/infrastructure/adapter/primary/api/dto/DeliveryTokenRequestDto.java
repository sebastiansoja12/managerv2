package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.List;
import java.util.Objects;

public final class DeliveryTokenRequestDto {
    private final List<DeliveryPackageRequestDto> deliveryPackageRequests;
    private final SupplierDto supplier;

    public DeliveryTokenRequestDto(final List<DeliveryPackageRequestDto> deliveryPackageRequests, final SupplierDto supplier) {
        this.deliveryPackageRequests = deliveryPackageRequests;
        this.supplier = supplier;
    }

    public List<DeliveryPackageRequestDto> getDeliveryPackageRequests() {
        return deliveryPackageRequests;
    }

    public SupplierDto getSupplier() {
        return supplier;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryTokenRequestDto other)) {
            return false;
        }
        return Objects.equals(deliveryPackageRequests, other.deliveryPackageRequests)
                && Objects.equals(supplier, other.supplier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryPackageRequests, supplier);
    }

    @Override
    public String toString() {
        return "DeliveryTokenRequestDto(deliveryPackageRequests=" + deliveryPackageRequests
                + ", supplier=" + supplier + ")";
    }
}
