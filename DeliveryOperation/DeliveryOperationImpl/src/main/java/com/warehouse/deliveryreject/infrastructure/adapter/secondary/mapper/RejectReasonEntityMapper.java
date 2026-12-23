package com.warehouse.deliveryreject.infrastructure.adapter.secondary.mapper;

import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity.RejectReasonEntity;

public final class RejectReasonEntityMapper {

    private static final String DEFAULT_RECIPIENT = "Jan Kowalski";

    private RejectReasonEntityMapper() {
    }

    public static RejectReasonEntity toEntity(final DeliveryReject deliveryReject) {
        return new RejectReasonEntity(deliveryReject.deliveryRejectId(), deliveryReject.rejectReason().value(),
                deliveryReject.shipmentId(), DEFAULT_RECIPIENT, deliveryReject.departmentId(),
                deliveryReject.supplierId(), deliveryReject.deliveryStatus().name());
    }
}
