package com.warehouse.deliverycollect.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;

public record CollectDetail(TrackingNumber trackingNumber, CollectType collectType) {

    public CollectDetail preferScanned(final CollectDetail other) {
        return other.collectType == CollectType.SCANNED ? other : this;
    }
}
