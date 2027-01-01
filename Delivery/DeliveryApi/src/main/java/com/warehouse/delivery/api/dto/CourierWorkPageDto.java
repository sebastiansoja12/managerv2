package com.warehouse.delivery.api.dto;

import java.util.List;

public record CourierWorkPageDto(List<CourierWorkItemDto> items, int page, int size, boolean hasNext) {
}
