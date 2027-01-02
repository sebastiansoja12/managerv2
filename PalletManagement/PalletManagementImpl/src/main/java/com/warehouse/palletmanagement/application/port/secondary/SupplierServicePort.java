package com.warehouse.palletmanagement.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.palletmanagement.domain.vo.PalletCourier;

import java.util.Optional;

public interface SupplierServicePort {

    Optional<PalletCourier> findActiveCourier(final SupplierCode supplierCode);
}
