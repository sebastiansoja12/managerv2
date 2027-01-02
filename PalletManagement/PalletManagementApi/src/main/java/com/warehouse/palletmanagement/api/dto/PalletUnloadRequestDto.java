package com.warehouse.palletmanagement.api.dto;

import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.commonassets.identificator.SupplierCode;

public record PalletUnloadRequestDto(PalletTrackingNumber trackingNumber, SupplierCode supplierCode) {
}
