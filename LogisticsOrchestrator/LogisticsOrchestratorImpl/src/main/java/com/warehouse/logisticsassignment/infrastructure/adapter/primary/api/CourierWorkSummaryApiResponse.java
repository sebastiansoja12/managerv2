package com.warehouse.logisticsassignment.infrastructure.adapter.primary.api;

public record CourierWorkSummaryApiResponse(SupplierIdDto supplierId, long toDo, long failed, long completed) {
}
