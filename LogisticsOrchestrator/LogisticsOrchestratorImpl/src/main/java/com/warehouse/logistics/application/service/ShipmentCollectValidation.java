package com.warehouse.logistics.application.service;

import java.util.List;

import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.vo.CollectDetail;

public record ShipmentCollectValidation(List<CollectDetail> accepted, List<ShipmentCollectDetail> rejected) {

    public boolean allRejected() {
        return accepted.isEmpty() && !rejected.isEmpty();
    }
}
