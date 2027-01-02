package com.warehouse.logisticsassignment.infrastructure.adapter.primary.mapper;

import java.util.Optional;
import java.util.Map;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryReadItemResponseDto;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryReadPageResponseDto;

public class DeliveryReadModelResponseMapper {

    public DeliveryReadPageResponseDto map(final DeliveryReadPage page,
                                           final Map<ShipmentId, TrackingNumber> trackingNumbers) {
        return new DeliveryReadPageResponseDto(page.items().stream().map(item -> map(item, trackingNumbers)).toList(),
                page.page(), page.size(), page.hasNext());
    }

    private DeliveryReadItemResponseDto map(final DeliveryReadItem item,
                                            final Map<ShipmentId, TrackingNumber> trackingNumbers) {
        return new DeliveryReadItemResponseDto(
                item.deliveryId().getId(),
                item.shipmentId() == null ? null : String.valueOf(item.shipmentId().getValue()),
                Optional.ofNullable(item.shipmentId()).map(trackingNumbers::get).map(TrackingNumber::value).orElse(null),
                item.targetType().name(),
                item.targetId(),
                item.type().name(),
                item.deliveryStatus() == null ? null : item.deliveryStatus().name(),
                item.status().name(),
                item.originDepartmentId() == null ? null : String.valueOf(item.originDepartmentId().getValue()),
                item.destinationDepartmentId() == null ? null
                        : String.valueOf(item.destinationDepartmentId().getValue()),
                item.currentDepartmentId() == null ? null : String.valueOf(item.currentDepartmentId().getValue()),
                item.method() == null ? null : item.method().name(),
                item.stepCount(),
                item.createdAt(),
                item.deliveredAt(),
                item.supplierId() == null ? null : String.valueOf(item.supplierId().value()),
                item.lastStepStatus() == null ? null : item.lastStepStatus().name());
    }
}
