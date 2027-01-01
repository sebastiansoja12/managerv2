package com.warehouse.delivery.application.port.primary.command;

import com.warehouse.commonassets.identificator.SupplierId;

public record SearchCourierWorkCommand(CourierWorkFilter filter, SupplierId supplierId, int page, int size) {
}
