package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.ShipmentKafkaEventMapper;

@Component
public class ShipmentKafkaListener {

    public static final String REPLAY_TOPIC_SUFFIX = ".retry-0";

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
                    "${manager.kafka.topics.shipment-created:shipment.created}",
                    "${manager.kafka.topics.shipment-events:shipment.events}"
                            + ".${spring.kafka.consumer.group-id:route-tracker-flow}" + REPLAY_TOPIC_SUFFIX,
                    "${manager.kafka.topics.shipment-created:shipment.created}"
                            + ".${spring.kafka.consumer.group-id:route-tracker-flow}" + REPLAY_TOPIC_SUFFIX},
            groupId = "${spring.kafka.consumer.group-id:route-tracker-flow}"
    )
    public void handle(final ShipmentChangedIntegrationEvent message) {
        final RouteLogStateChangeCommand command = this.shipmentKafkaEventMapper.map(message);
        this.routeTrackerLogPort.createOrChangeState(command);
        if (log.isInfoEnabled()) {
            log.info("Processed shipment event {} for {}", command.change().eventType(), command.target().id());
        }
    }
}
