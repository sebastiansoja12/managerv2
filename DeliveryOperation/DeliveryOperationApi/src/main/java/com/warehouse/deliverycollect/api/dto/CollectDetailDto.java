package com.warehouse.deliverycollect.api.dto;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record CollectDetailDto(TrackingNumber trackingNumber, CollectTypeDto collectType) {
}
