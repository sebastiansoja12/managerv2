package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.PalletChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.PalletKafkaEventMapper;

@Component
public class PalletKafkaListener {

    public static final String REPLAY_TOPIC_SUFFIX = ".retry-0";

    private static final Logger log = LoggerFactory.getLogger(PalletKafkaListener.class);

    private final RouteTrackerLogPort routeTrackerLogPort;

    private final PalletKafkaEventMapper palletKafkaEventMapper;

    public PalletKafkaListener(final RouteTrackerLogPort routeTrackerLogPort,
                               final PalletKafkaEventMapper palletKafkaEventMapper) {
        this.routeTrackerLogPort = routeTrackerLogPort;
        this.palletKafkaEventMapper = palletKafkaEventMapper;
    }

    @KafkaListener(
            topics = {"${manager.kafka.topics.pallet-events:pallet.events}",
                    "${manager.kafka.topics.pallet-events:pallet.events}"
                            + ".${spring.kafka.consumer.group-id:route-tracker-flow}"
                            + REPLAY_TOPIC_SUFFIX},
            groupId = "${spring.kafka.consumer.group-id:route-tracker-flow}"
    )
    public void handle(final PalletChangedIntegrationEvent message) {
        final RouteLogStateChangeCommand command = this.palletKafkaEventMapper.map(message);
        this.routeTrackerLogPort.createOrChangeState(command);
        if (log.isInfoEnabled()) {
            log.info("Processed pallet event {} for {}", command.change().eventType(), command.target().id());
        }
    }
}
