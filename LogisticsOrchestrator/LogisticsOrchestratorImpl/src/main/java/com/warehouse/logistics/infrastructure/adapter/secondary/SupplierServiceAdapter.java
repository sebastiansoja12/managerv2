package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.supplier.api.SupplierApiService;

public class SupplierServiceAdapter implements SupplierServicePort {

    private final SupplierApiService supplierApiService;

    private final TenantContextProvider operatorContextProvider;

    public SupplierServiceAdapter(final SupplierApiService supplierApiService,
                                  final TenantContextProvider operatorContextProvider) {
        this.supplierApiService = supplierApiService;
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public Optional<SupplierAssignment> findCurrentSupplier() {
        return operatorContextProvider.currentContext()
                .map(TenantDetails::userId)
                .flatMap(supplierApiService::findProfileByUserId)
                .map(profile -> new SupplierAssignment(profile.supplierId(), profile.vehicleId()));
    }
}
