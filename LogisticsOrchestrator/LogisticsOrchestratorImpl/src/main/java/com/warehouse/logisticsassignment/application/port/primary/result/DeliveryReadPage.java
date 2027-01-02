package com.warehouse.logisticsassignment.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;

import java.util.List;
import java.util.Objects;

public record DeliveryReadPage(List<DeliveryReadItem> items, int page, int size, boolean hasNext) {

    public DeliveryReadPage {
        items = List.copyOf(items);
    }

    public List<ShipmentId> shipmentIds() {
        return this.items.stream()
                .map(DeliveryReadItem::shipmentId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }
}
