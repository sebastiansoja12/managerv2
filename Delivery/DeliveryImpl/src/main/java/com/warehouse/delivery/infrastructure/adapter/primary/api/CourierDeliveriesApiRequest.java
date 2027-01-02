package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CourierDeliveriesApiRequest(@Min(0) Integer offset, @Min(1) @Max(100) Integer limit) {

    private static final int DEFAULT_LIMIT = 25;

    public CourierDeliveriesApiRequest {
        offset = offset == null ? 0 : offset;
        limit = limit == null ? DEFAULT_LIMIT : limit;
    }
}
