package com.warehouse.routetracker.infrastructure.adapter.primary.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;

import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.vo.PalletChange;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.PalletId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.PalletChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.mapper.PalletKafkaEventMapper;

import tools.jackson.databind.json.JsonMapper;

class PalletEventContractTest {

    private static final Path EVENT = Path.of("src/test/resources/events/pallet-changed.json");

    private static final Path PUBLISHED_STATUSES = Path.of("../../PalletHandlingManager/PalletHandlingManagerCore"
            + "/src/main/java/com/warehouse/pallet/domain/enumeration/PalletStatus.java");

    private final StringJacksonJsonMessageConverter converter =
            new StringJacksonJsonMessageConverter(JsonMapper.builder().build());

    private final PalletKafkaEventMapper mapper = new PalletKafkaEventMapper();

    @Test
    void shouldReadEveryStatusPublishedByPalletHandlingManager() throws IOException {
        final String event = Files.readString(EVENT);
        final List<String> publishedStatuses = publishedStatuses();

        assertThat(publishedStatuses).contains("CREATED", "IN_TRANSIT", "CANCELLED");
        assertThat(publishedStatuses.stream()
                .map(status -> command(event.replace("\"IN_TRANSIT\"", '"' + status + '"')))
                .map(command -> ((PalletChange) command.change()).palletStatus().name()))
                .containsExactlyElementsOf(publishedStatuses);
    }

    @Test
    void shouldMapEventToPalletChange() throws IOException {
        assertThat(command(Files.readString(EVENT))).isEqualTo(new RouteLogStateChangeCommand(
                RouteLogTarget.pallet(new PalletId("5e1c0c0a-7f0f-4c0e-9d42-1f6f0f1f2a11")),
                new PalletChange(
                        new EventId(UUID.fromString("7ecaa82b-eda9-4b5d-ae9f-933f9adaee30")),
                        "pallet.status-changed",
                        PalletStatus.IN_TRANSIT,
                        LocalDateTime.ofInstant(Instant.parse("2026-12-25T11:00:00.123Z"), ZoneId.systemDefault()),
                        new TenantId(3L),
                        new DepartmentId(30L),
                        new UserId(4L),
                        "LOADED -> IN_TRANSIT")));
    }

    @Test
    void shouldMapSystemChangeWithoutUser() throws IOException {
        final String event = Files.readString(EVENT)
                .replace("{\"value\": 30}", "null")
                .replace("{\"value\": 4}", "null");

        assertThat(command(event).change().userId()).isNull();
        assertThat(command(event).change().departmentId()).isNull();
    }

    private RouteLogStateChangeCommand command(final String event) {
        return mapper.map((PalletChangedIntegrationEvent) converter.toMessage(
                new ConsumerRecord<>("pallet.events", 0, 0L, "p1", event), null, null,
                PalletChangedIntegrationEvent.class).getPayload());
    }

    private List<String> publishedStatuses() throws IOException {
        final String source = Files.readString(PUBLISHED_STATUSES);
        return Pattern.compile("[A-Z_]{2,}").matcher(source.substring(source.indexOf('{'), source.indexOf(';', source.indexOf('{'))))
                .results().map(MatchResult::group).toList();
    }
}
