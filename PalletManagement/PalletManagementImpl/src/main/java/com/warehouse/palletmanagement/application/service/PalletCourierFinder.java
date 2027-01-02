package com.warehouse.palletmanagement.application.service;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.palletmanagement.application.port.secondary.SupplierServicePort;
import com.warehouse.palletmanagement.domain.exception.PalletRequestRejectedException;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;

public class PalletCourierFinder {

    private final SupplierServicePort supplierServicePort;

    public PalletCourierFinder(final SupplierServicePort supplierServicePort) {
        this.supplierServicePort = supplierServicePort;
    }

    public PalletCourier find(final SupplierCode supplierCode) {
        if (supplierCode == null) {
            return null;
        }
        return this.supplierServicePort.findActiveCourier(supplierCode)
                .orElseThrow(() -> new PalletRequestRejectedException(400,
                        ProblemCode.PALLET_COURIER_NOT_FOUND.name(), "Courier code is unknown or inactive"));
    }
}
