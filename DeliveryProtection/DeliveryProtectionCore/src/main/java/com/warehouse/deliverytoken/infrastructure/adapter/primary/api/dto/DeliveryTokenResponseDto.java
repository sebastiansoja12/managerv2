package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.List;
import java.util.Objects;

public final class DeliveryTokenResponseDto {
    private final List<SupplierSignatureDto> supplierSignature;
    private final String supplierCode;

    public DeliveryTokenResponseDto(final List<SupplierSignatureDto> supplierSignature, final String supplierCode) {
        this.supplierSignature = supplierSignature;
        this.supplierCode = supplierCode;
    }

    public List<SupplierSignatureDto> getSupplierSignature() {
        return supplierSignature;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryTokenResponseDto other)) {
            return false;
        }
        return Objects.equals(supplierSignature, other.supplierSignature)
                && Objects.equals(supplierCode, other.supplierCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierSignature, supplierCode);
    }

    @Override
    public String toString() {
        return "DeliveryTokenResponseDto(supplierSignature=" + supplierSignature
                + ", supplierCode=" + supplierCode + ")";
    }
}
