package com.warehouse.deliverytoken.domain.vo;

import java.util.Objects;

public final class ProtectedDelivery {
    private final String protectionToken;
    private final String deliveryId;

    public ProtectedDelivery(final String protectionToken, final String deliveryId) {
        this.protectionToken = protectionToken;
        this.deliveryId = deliveryId;
    }

    public String getProtectionToken() {
        return protectionToken;
    }

    public String getDeliveryId() {
        return deliveryId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProtectedDelivery other)) {
            return false;
        }
        return Objects.equals(protectionToken, other.protectionToken)
                && Objects.equals(deliveryId, other.deliveryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(protectionToken, deliveryId);
    }

    @Override
    public String toString() {
        return "ProtectedDelivery(protectionToken=" + protectionToken
                + ", deliveryId=" + deliveryId + ")";
    }
}
