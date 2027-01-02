package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierProfileDto;

public class SupplierServiceAdapter implements SupplierServicePort {

    private final SupplierApiService supplierApiService;

    private final SupplierConfigurationApiService supplierConfigurationApiService;

    private final TenantContextProvider tenantContextProvider;

    public SupplierServiceAdapter(final SupplierApiService supplierApiService,
                                  final SupplierConfigurationApiService supplierConfigurationApiService,
                                  final TenantContextProvider tenantContextProvider) {
        this.supplierApiService = supplierApiService;
        this.supplierConfigurationApiService = supplierConfigurationApiService;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public Optional<SupplierAssignment> findCurrentSupplier() {
        return tenantContextProvider.currentContext()
                .map(TenantDetails::userId)
                .flatMap(supplierApiService::findProfileByUserId)
                .map(profile -> new SupplierAssignment(profile.supplierId(), profile.vehicleId()));
    }

    @Override
    public Optional<SupplierAssignment> findActiveSupplier(final SupplierCode supplierCode) {
        return supplierApiService.findProfileByCode(supplierCode)
                .filter(SupplierProfileDto::active)
                .map(profile -> new SupplierAssignment(profile.supplierId(), profile.vehicleId()));
    }

    @Override
    public boolean allowsCollectionByAnotherCourier(final SupplierId supplierId) {
        return supplierConfigurationApiService.findBySupplierId(supplierId)
                .filter(configuration ->
                        configuration.isEnabled(SupplierSetting.ALLOW_COLLECTION_BY_ANOTHER_COURIER))
                .isPresent();
    }
}
