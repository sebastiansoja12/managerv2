package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.logistics.application.port.secondary.SupplierRepository;
import com.warehouse.logistics.infrastructure.adapter.secondary.entity.SupplierEntity;

public class SupplierRepositoryImpl implements SupplierRepository {

    private final SupplierReadRepository repository;

    public SupplierRepositoryImpl(final SupplierReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean validBySupplierCode(final String supplierCode) {
        final SupplierEntity supplierEntity = repository.findBySupplierCode(supplierCode).orElse(null);
        return supplierEntity != null && supplierEntity.isActive();
    }

}
