package com.warehouse.deliverycollect.domain.validator;

import com.warehouse.commonassets.helper.Result;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.model.DeliveryCollect;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.PickupRequirements;

public class PickupScanValidator {

    public Result<CollectDetail, CollectFailureReason> validate(final CollectDetail collectDetail,
                                                                final DeliveryCollect deliveryCollect,
                                                                final PickupRequirements pickupRequirements) {
        if (!pickupRequirements.scanRequired()) {
            return Result.success(collectDetail);
        }
        if (isManual(collectDetail)) {
            return Result.failure(CollectFailureReason.SCAN_REQUIRED);
        }
        if (!pickupRequirements.skipInvalidShipments()
                && deliveryCollect.collectDetails().stream().anyMatch(this::isManual)) {
            return Result.failure(CollectFailureReason.REQUEST_REJECTED);
        }
        return Result.success(collectDetail);
    }

    private boolean isManual(final CollectDetail collectDetail) {
        return collectDetail.collectType() == CollectType.MANUAL;
    }
}
