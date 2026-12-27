package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentEventData(ShipmentId shipmentId, ShipmentStatus shipmentStatus, LocalDateTime updatedAt) {
}
