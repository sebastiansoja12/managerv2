package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

import java.util.Optional;

public interface SupplierServicePort {

    Optional<SupplierAssignment> findCurrentSupplier();

    boolean allowsCollectionByAnotherCourier(final SupplierId supplierId);

    boolean validBySupplierCode(final SupplierCode supplierCode);
}
