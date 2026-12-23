package com.warehouse.deliveryreject.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;

public interface SupplierServicePort {
    Optional<SupplierId> findIdByCode(final SupplierCode supplierCode);
}
