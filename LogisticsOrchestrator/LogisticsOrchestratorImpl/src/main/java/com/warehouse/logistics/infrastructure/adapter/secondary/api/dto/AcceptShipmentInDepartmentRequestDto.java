package com.warehouse.logistics.infrastructure.adapter.secondary.api.dto;

import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record AcceptShipmentInDepartmentRequestDto(TrackingNumber trackingNumber, SupplierCode deliveringSupplierCode) {
}
