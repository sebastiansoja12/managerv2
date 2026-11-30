package com.warehouse.deliverytoken.domain.vo;

import java.util.List;
import java.util.Objects;

public final class DeliveryTokenResponse {
    private final List<DeliveryPackageResponse> packageResponses;
    private final String supplierCode;

    public DeliveryTokenResponse(final List<DeliveryPackageResponse> packageResponses, final String supplierCode) {
        this.packageResponses = packageResponses;
        this.supplierCode = supplierCode;
    }

    public List<DeliveryPackageResponse> getPackageResponses() {
        return packageResponses;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryTokenResponse other)) {
            return false;
        }
        return Objects.equals(packageResponses, other.packageResponses)
                && Objects.equals(supplierCode, other.supplierCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(packageResponses, supplierCode);
    }

    @Override
    public String toString() {
        return "DeliveryTokenResponse(packageResponses=" + packageResponses
                + ", supplierCode=" + supplierCode + ")";
    }
}
