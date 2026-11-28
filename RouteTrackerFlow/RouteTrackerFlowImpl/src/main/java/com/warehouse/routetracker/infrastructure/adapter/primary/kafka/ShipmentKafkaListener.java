package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import com.warehouse.routetracker.domain.model.ShipmentStatusStateChangeCommand;
import com.warehouse.routetracker.domain.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.ShipmentKafkaEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(ShipmentKafkaListener.class);

    private final RouteTrackerLogPort routeTrackerLogPort;
    private final ShipmentKafkaEventMapper shipmentKafkaEventMapper;

    public ShipmentKafkaListener(final RouteTrackerLogPort routeTrackerLogPort,
                                 final ShipmentKafkaEventMapper shipmentKafkaEventMapper) {
        this.routeTrackerLogPort = routeTrackerLogPort;
        this.shipmentKafkaEventMapper = shipmentKafkaEventMapper;
    }

    @KafkaListener(
            topics = {"${manager.kafka.topics.shipment-events:shipment.events}",
                    "${manager.kafka.topics.shipment-created:shipment.created}"},
            groupId = "${spring.kafka.consumer.group-id:route-tracker-flow}"
    )
    public void handle(final ShipmentChangedIntegrationEvent message) {
        final ShipmentStatusStateChangeCommand command = this.shipmentKafkaEventMapper.map(message);
        this.routeTrackerLogPort.createOrChangeShipmentState(command);
        log.info("Processed shipment event {} for {}", command.eventType(), command.shipmentId().value());
    }

}
