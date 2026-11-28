package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

public final class SupplierDto {
    private final String supplierCode;

    public SupplierDto(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierDto other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode);
    }

    @Override
    public String toString() {
        return "SupplierDto(supplierCode=" + supplierCode + ")";
    }
}
