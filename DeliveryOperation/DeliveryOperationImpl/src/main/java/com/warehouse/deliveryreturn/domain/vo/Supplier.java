package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;

public class Supplier {
    private final SupplierId supplierId;
    private final SupplierCode supplierCode;

    public Supplier(final SupplierId supplierId, final SupplierCode supplierCode) {
        this.supplierId = supplierId;
        this.supplierCode = supplierCode;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public SupplierCode getSupplierCode() {
        return supplierCode;
    }
}
