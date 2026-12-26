package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper;

import org.springframework.stereotype.Component;

import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot.ShipmentEventData;

@Component
public class ShipmentKafkaEventMapper {

    public RouteLogStateChangeCommand map(final ShipmentChangedIntegrationEvent event) {
        final ShipmentEventData payload = event.payload();
        return new RouteLogStateChangeCommand(
                RouteLogTarget.shipment(new ShipmentId(payload.shipmentId().value())),
                new ShipmentChange(
                        event.eventId() == null ? null : new EventId(event.eventId()),
                        event.eventType(),
                        ShipmentStatus.valueOf(payload.shipmentStatus().name()),
                        payload.updatedAt(),
                        event.tenantId(),
                        event.departmentId(),
                        event.userId()));
    }
}
