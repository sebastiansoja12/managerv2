package com.warehouse.deliverytoken.domain.vo;

import java.util.Objects;

public final class DeliveryPackageResponse {
    private final Parcel parcel;
    private final String supplierTokenServiceApplicationId;
    private final ProtectedDelivery protectedDelivery;

    public DeliveryPackageResponse(final Parcel parcel,
                                   final String supplierTokenServiceApplicationId,
                                   final ProtectedDelivery protectedDelivery) {
        this.parcel = parcel;
        this.supplierTokenServiceApplicationId = supplierTokenServiceApplicationId;
        this.protectedDelivery = protectedDelivery;
    }

    public Parcel getParcel() {
        return parcel;
    }

    public String getSupplierTokenServiceApplicationId() {
        return supplierTokenServiceApplicationId;
    }

    public ProtectedDelivery getProtectedDelivery() {
        return protectedDelivery;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryPackageResponse other)) {
            return false;
        }
        return Objects.equals(parcel, other.parcel)
                && Objects.equals(supplierTokenServiceApplicationId, other.supplierTokenServiceApplicationId)
                && Objects.equals(protectedDelivery, other.protectedDelivery);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcel, supplierTokenServiceApplicationId, protectedDelivery);
    }

    @Override
    public String toString() {
        return "DeliveryPackageResponse(parcel=" + parcel
                + ", supplierTokenServiceApplicationId=" + supplierTokenServiceApplicationId
                + ", protectedDelivery=" + protectedDelivery + ")";
    }
}
