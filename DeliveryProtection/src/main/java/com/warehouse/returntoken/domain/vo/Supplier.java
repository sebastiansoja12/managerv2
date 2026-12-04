package com.warehouse.returntoken.domain.vo;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;

public record Supplier(SupplierId supplierId, SupplierCode supplierCode) {
}
