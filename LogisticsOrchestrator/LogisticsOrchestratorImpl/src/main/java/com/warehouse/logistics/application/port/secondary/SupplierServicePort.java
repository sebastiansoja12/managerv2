package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

import java.util.Optional;

public interface SupplierServicePort {

    Optional<SupplierAssignment> findCurrentSupplier();

    Optional<SupplierAssignment> findActiveSupplier(final SupplierCode supplierCode);

    boolean allowsCollectionByAnotherCourier(final SupplierId supplierId);
}
