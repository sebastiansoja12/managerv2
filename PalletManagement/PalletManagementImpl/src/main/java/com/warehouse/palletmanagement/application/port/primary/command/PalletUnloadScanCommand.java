package com.warehouse.palletmanagement.application.port.primary.command;

import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.commonassets.identificator.SupplierCode;

public record PalletUnloadScanCommand(PalletTrackingNumber trackingNumber, SupplierCode supplierCode) {
}
