package com.warehouse.logisticsassignment.infrastructure.adapter.primary.api;

import java.util.List;

public record CourierWorkReassignApiResponse(List<DeliveryIdDto> changedDeliveryIds) {
}
