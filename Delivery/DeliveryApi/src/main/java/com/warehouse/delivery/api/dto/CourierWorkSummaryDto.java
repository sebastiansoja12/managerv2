package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.identificator.SupplierId;

public record CourierWorkSummaryDto(SupplierId supplierId, long toDo, long failed, long completed) {
}
