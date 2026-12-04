package com.warehouse.deliverytoken.domain.vo;

import java.util.Objects;

public final class DeliveryPackageRequest {
    private final Parcel parcel;
    private final Delivery delivery;

    public DeliveryPackageRequest(final Parcel parcel, final Delivery delivery) {
        this.parcel = parcel;
        this.delivery = delivery;
    }

    public Parcel getParcel() {
        return parcel;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryPackageRequest other)) {
            return false;
        }
        return Objects.equals(parcel, other.parcel)
                && Objects.equals(delivery, other.delivery);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcel, delivery);
    }

    @Override
    public String toString() {
        return "DeliveryPackageRequest(parcel=" + parcel
                + ", delivery=" + delivery + ")";
    }
}
