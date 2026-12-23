package com.warehouse.deliveryreject.infrastructure.adapter.secondary;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.deliveryreject.application.port.secondary.SupplierServicePort;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.dto.SupplierProfileDto;

public class SupplierServiceAdapter implements SupplierServicePort {

    private static final Logger log = LoggerFactory.getLogger(SupplierServiceAdapter.class);

    private final SupplierApiService supplierApiService;

    public SupplierServiceAdapter(final SupplierApiService supplierApiService) {
        this.supplierApiService = supplierApiService;
    }

    @Override
    public Optional<SupplierId> findIdByCode(final SupplierCode supplierCode) {
        if (supplierCode == null || supplierCode.value() == null || supplierCode.value().isBlank()) {
            return Optional.empty();
        }
        final Optional<SupplierId> supplierId = this.supplierApiService.findProfileByCode(supplierCode)
                .map(SupplierProfileDto::supplierId);
        if (supplierId.isEmpty()) {
            log.warn("Supplier with code {} not found, reject is saved without supplier", supplierCode.value());
        }
        return supplierId;
    }
}
