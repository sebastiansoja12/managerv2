package com.warehouse.logistics.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.domain.enumeration.CollectType;

public record CollectDetail(TrackingNumber trackingNumber, CollectType collectType) {
}
