package com.warehouse.deliveryhandover.infrastructure.adapter.primary.dto;

public record HandoverRequirementsDto(boolean handoverTokenRequired,
                                      boolean allowNeighbourDelivery,
                                      boolean allowSafePlaceDelivery) {
}
