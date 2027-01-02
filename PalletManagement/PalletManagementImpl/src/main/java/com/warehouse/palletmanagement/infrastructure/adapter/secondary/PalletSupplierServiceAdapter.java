package com.warehouse.palletmanagement.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.palletmanagement.application.port.secondary.SupplierServicePort;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.supplier.api.dto.SupplierProfileDto;

import java.util.Optional;

public class PalletSupplierServiceAdapter implements SupplierServicePort {

    private final SupplierApiService supplierApiService;

    public PalletSupplierServiceAdapter(final SupplierApiService supplierApiService) {
        this.supplierApiService = supplierApiService;
    }

    @Override
    public Optional<PalletCourier> findActiveCourier(final SupplierCode supplierCode) {
        return this.supplierApiService.findProfileByCode(supplierCode)
                .filter(SupplierProfileDto::active)
                .map(profile -> new PalletCourier(profile.supplierId(), profile.vehicleId()));
    }
}
