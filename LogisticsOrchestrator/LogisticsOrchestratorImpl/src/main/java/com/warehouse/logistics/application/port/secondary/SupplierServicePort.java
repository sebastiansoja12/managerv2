package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.domain.vo.SupplierAssignment;

import java.util.Optional;

public interface SupplierServicePort {

    Optional<SupplierAssignment> findCurrentSupplier();
}
