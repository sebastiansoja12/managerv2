package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.warehouse.routetracker.application.port.primary.RouteLogPort;
import com.warehouse.routetracker.application.port.primary.command.RecordShipmentChangeCommand;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.ShipmentKafkaEventMapper;

@Component
public class ShipmentKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(ShipmentKafkaListener.class);

    private final RouteLogPort routeLogPort;

    private final ShipmentKafkaEventMapper shipmentKafkaEventMapper;

    public ShipmentKafkaListener(final RouteLogPort routeLogPort,
                                 final ShipmentKafkaEventMapper shipmentKafkaEventMapper) {
        this.routeLogPort = routeLogPort;
        this.shipmentKafkaEventMapper = shipmentKafkaEventMapper;
    }

    @KafkaListener(
            topics = {"${manager.kafka.topics.shipment-events:shipment.events}",
                    "${manager.kafka.topics.shipment-created:shipment.created}"},
            groupId = "${spring.kafka.consumer.group-id:route-tracker-flow}"
    )
    public void handle(final ShipmentChangedIntegrationEvent message) {
        final RecordShipmentChangeCommand command = this.shipmentKafkaEventMapper.map(message);
        this.routeLogPort.record(command);
        log.info("Processed shipment event {} for {}", command.change().eventType(), command.shipmentId().value());
    }
}
