package com.warehouse.deliverytoken.domain.vo;

import java.util.Objects;

public final class Supplier {
    private final String supplierCode;

    public Supplier(final String supplierCode) {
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
        if (!(o instanceof Supplier other)) {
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
        return "Supplier(supplierCode=" + supplierCode + ")";
    }
}
