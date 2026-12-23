package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api;

public record CourierWorkSummaryApiResponse(SupplierIdDto supplierId, long toDo, long failed, long completed) {
}
