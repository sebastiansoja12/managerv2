package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;

import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.ShipmentKafkaEventMapper;

import tools.jackson.databind.json.JsonMapper;

class ShipmentEventContractTest {

    private static final Path EVENT = Path.of("src/test/resources/events/shipment-status-changed.json");

    private static final Path PUBLISHED_STATUSES = Path.of(
            "../../Common/src/main/java/com/warehouse/commonassets/enumeration/ShipmentStatus.java");

    private final StringJacksonJsonMessageConverter converter =
            new StringJacksonJsonMessageConverter(JsonMapper.builder().build());

    private final ShipmentKafkaEventMapper mapper = new ShipmentKafkaEventMapper();

    @Test
    void shouldReadEveryStatusPublishedByShipmentManagement() throws IOException {
        final String event = Files.readString(EVENT);
        final List<String> publishedStatuses = publishedStatuses();

        assertThat(publishedStatuses).contains("CREATED", "UNDELIVERABLE", "OUT_FOR_DELIVERY");
        assertThat(publishedStatuses.stream()
                .map(status -> command(event.replace("\"SENT\"", '"' + status + '"')))
                .map(command -> ((ShipmentChange) command.change()).shipmentStatus().name()))
                .containsExactlyElementsOf(publishedStatuses);
    }

    @Test
    void shouldMapEventIdTypeAndContext() throws IOException {
        assertThat(command(Files.readString(EVENT))).isEqualTo(new RouteLogStateChangeCommand(
                RouteLogTarget.shipment(new ShipmentId(345678L)),
                new ShipmentChange(
                        new EventId(UUID.fromString("7ecaa82b-eda9-4b5d-ae9f-933f9adaee29")),
                        "shipment.status.changed",
                        ShipmentStatus.SENT,
                        LocalDateTime.of(2026, 12, 25, 12, 0, 0, 123_456_000),
                        new TenantId(3L),
                        new DepartmentId(30L),
                        new UserId(4L))));
    }

    @Test
    void shouldMapEventPublishedWithoutEnvelopeId() throws IOException {
        final String event = Files.readString(EVENT)
                .replace("\"eventId\": \"7ecaa82b-eda9-4b5d-ae9f-933f9adaee29\",", "");

        assertThat(command(event).change().eventId()).isNull();
    }

    private RouteLogStateChangeCommand command(final String event) {
        return mapper.map((ShipmentChangedIntegrationEvent) converter.toMessage(
                new ConsumerRecord<>("shipment.events", 0, 0L, "345678", event), null, null,
                ShipmentChangedIntegrationEvent.class).getPayload());
    }

    private List<String> publishedStatuses() throws IOException {
        final String source = Files.readString(PUBLISHED_STATUSES);
        return Pattern.compile("[A-Z_]{2,}").matcher(source.substring(source.indexOf('{')))
                .results().map(MatchResult::group).toList();
    }
}
