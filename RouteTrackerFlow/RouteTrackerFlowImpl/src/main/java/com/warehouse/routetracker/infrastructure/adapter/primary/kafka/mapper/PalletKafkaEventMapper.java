package com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.stereotype.Component;

import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.vo.PalletChange;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.PalletId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.PalletChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.snapshot.PalletEventData;

@Component
public class PalletKafkaEventMapper {

    public RouteLogStateChangeCommand map(final PalletChangedIntegrationEvent event) {
        final PalletEventData payload = event.payload();
        return new RouteLogStateChangeCommand(
                RouteLogTarget.pallet(new PalletId(payload.palletId().value())),
                new PalletChange(
                        new EventId(event.eventId()),
                        event.eventType(),
                        PalletStatus.valueOf(payload.palletStatus().name()),
                        LocalDateTime.ofInstant(event.occurredAt(), ZoneId.systemDefault()),
                        event.tenantId(),
                        event.departmentId(),
                        event.userId(),
                        payload.details()));
    }
}
