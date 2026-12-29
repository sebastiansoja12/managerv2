package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.util.List;

public record DeliveryPageApiResponse(List<DeliveryListItemApiDto> items,
                                      int page,
                                      int size,
                                      boolean hasNext) {
}
