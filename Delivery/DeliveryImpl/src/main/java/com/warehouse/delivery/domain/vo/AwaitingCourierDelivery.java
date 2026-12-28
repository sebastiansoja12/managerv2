package com.warehouse.delivery.domain.vo;


import com.warehouse.delivery.domain.model.Delivery;

public record AwaitingCourierDelivery(Delivery delivery, DeliveryAssignmentCursor position) {
}
