package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;

public record ReturnCourier(DepartmentCode departmentCode, SupplierCode supplierCode) {
}
