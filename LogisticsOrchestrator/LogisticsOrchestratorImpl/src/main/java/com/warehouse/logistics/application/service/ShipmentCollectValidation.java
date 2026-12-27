package com.warehouse.logistics.application.service;

import java.util.List;

import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.enumeration.CollectFailureReason;
import com.warehouse.logistics.domain.vo.CollectDetail;

public record ShipmentCollectValidation(List<CollectDetail> accepted, List<ShipmentCollectDetail> rejected) {

    public List<ShipmentCollectDetail> assignedToAnotherCourier() {
        return rejected.stream()
                .filter(detail -> CollectFailureReason.ASSIGNED_TO_ANOTHER_COURIER.name().equals(detail.errorCode()))
                .toList();
    }

    public boolean allRejected() {
        return accepted.isEmpty() && !rejected.isEmpty();
    }
}
