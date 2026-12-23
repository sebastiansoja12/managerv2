package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api;

public record CourierWorkSummaryApiResponse(String supplierId, long toDo, long failed, long completed) {
}
