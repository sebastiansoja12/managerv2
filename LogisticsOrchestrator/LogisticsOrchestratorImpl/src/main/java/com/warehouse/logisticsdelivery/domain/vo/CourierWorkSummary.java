package com.warehouse.logisticsdelivery.domain.vo;

import com.warehouse.commonassets.identificator.SupplierId;

public record CourierWorkSummary(SupplierId supplierId, long toDo, long failed, long completed) {
}
