package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.util.List;

public record CourierIntakePageApiResponse(List<CourierIntakeApiDto> items, int page, int size, boolean hasNext) {
}
