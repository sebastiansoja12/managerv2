package com.warehouse.delivery.domain.vo;

public record DeliveryState(DeliverySnapshot snapshot, DeliveryRequestTimes requestTimes, Long version) {
}
