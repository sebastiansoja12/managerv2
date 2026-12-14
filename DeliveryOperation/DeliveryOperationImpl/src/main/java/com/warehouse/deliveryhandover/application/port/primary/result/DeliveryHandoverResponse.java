package com.warehouse.deliveryhandover.application.port.primary.result;

import java.util.List;

import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;

public record DeliveryHandoverResponse(List<HandoverResponse> results, boolean recipientSigned) {
}
