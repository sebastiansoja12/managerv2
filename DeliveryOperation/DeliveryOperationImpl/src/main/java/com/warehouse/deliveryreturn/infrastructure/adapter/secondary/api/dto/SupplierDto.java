package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

public class SupplierDto {
    private SupplierIdDto supplierId;
    private SupplierCodeDto supplierCode;

    public SupplierDto() {
    }

    public SupplierDto(final SupplierIdDto supplierId, final SupplierCodeDto supplierCode) {
        this.supplierId = supplierId;
        this.supplierCode = supplierCode;
    }

    public SupplierIdDto getSupplierId() {
        return supplierId;
    }

    public SupplierCodeDto getSupplierCode() {
        return supplierCode;
    }
}
