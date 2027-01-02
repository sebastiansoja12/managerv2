package com.warehouse.delivery.application.port.primary.result;

import java.util.List;

import com.warehouse.delivery.domain.vo.CourierIntake;

public record CourierIntakePage(List<CourierIntake> items, int page, int size, boolean hasNext) {

    public CourierIntakePage {
        items = List.copyOf(items);
    }
}
