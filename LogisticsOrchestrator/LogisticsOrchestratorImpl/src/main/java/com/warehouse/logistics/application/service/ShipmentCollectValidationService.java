package com.warehouse.logistics.application.service;

import java.util.ArrayList;
import java.util.List;

import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.domain.vo.CollectDetail;

public class ShipmentCollectValidationService {

    private final TrackingNumberValidator trackingNumberValidator;

    public ShipmentCollectValidationService(final TrackingNumberValidator trackingNumberValidator) {
        this.trackingNumberValidator = trackingNumberValidator;
    }

    public ShipmentCollectValidation validate(final List<CollectDetail> collectDetails) {
        final List<CollectDetail> accepted = new ArrayList<>();
        final List<ShipmentCollectDetail> rejected = new ArrayList<>();
        collectDetails.forEach(collectDetail -> trackingNumberValidator.validate(collectDetail)
                .orElse(accepted::add, failureReason -> rejected.add(new ShipmentCollectDetail(
                        collectDetail.trackingNumber(), null, false, failureReason.name(), failureReason.message()))));
        return new ShipmentCollectValidation(accepted, rejected);
    }
}
