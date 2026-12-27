package com.warehouse.logistics.application.service;

import java.util.ArrayList;
import java.util.List;

import com.warehouse.commonassets.helper.Result;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.enumeration.CollectFailureReason;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

public class ShipmentCollectValidationService {

    private final TrackingNumberValidator trackingNumberValidator;

    private final CollectAssignmentValidator collectAssignmentValidator;

    public ShipmentCollectValidationService(final TrackingNumberValidator trackingNumberValidator,
                                            final CollectAssignmentValidator collectAssignmentValidator) {
        this.trackingNumberValidator = trackingNumberValidator;
        this.collectAssignmentValidator = collectAssignmentValidator;
    }

    public ShipmentCollectValidation validate(final List<CollectDetail> collectDetails,
                                              final SupplierAssignment collectingCourier) {
        final List<CollectDetail> accepted = new ArrayList<>();
        final List<ShipmentCollectDetail> rejected = new ArrayList<>();
        collectDetails.forEach(collectDetail -> validate(collectDetail, collectingCourier)
                .orElse(accepted::add, failureReason -> rejected.add(new ShipmentCollectDetail(
                        collectDetail.trackingNumber(), null, false, failureReason.name(), failureReason.message()))));
        return new ShipmentCollectValidation(accepted, rejected);
    }

    private Result<CollectDetail, CollectFailureReason> validate(final CollectDetail collectDetail,
                                                                 final SupplierAssignment collectingCourier) {
        final Result<CollectDetail, CollectFailureReason> trackingNumberResult =
                trackingNumberValidator.validate(collectDetail);
        if (trackingNumberResult.isFailure()) {
            return trackingNumberResult;
        }
        return collectAssignmentValidator.validate(collectDetail, collectingCourier);
    }
}
