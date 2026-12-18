package com.warehouse.logistics.domain.validator;

import com.warehouse.commonassets.helper.Result;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.domain.enumeration.CollectFailureReason;
import com.warehouse.logistics.domain.vo.CollectDetail;

public class TrackingNumberValidator {

    public Result<CollectDetail, CollectFailureReason> validate(final CollectDetail collectDetail) {
        final TrackingNumber trackingNumber = collectDetail.trackingNumber();
        if (trackingNumber == null || trackingNumber.value() == null || trackingNumber.value().isBlank()) {
            return Result.failure(CollectFailureReason.MISSING_TRACKING_NUMBER);
        }
        return Result.success(collectDetail);
    }
}
