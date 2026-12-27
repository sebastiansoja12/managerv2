package com.warehouse.pallet.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.PalletId;
import com.warehouse.pallet.configuration.identificator.TenantId;
import com.warehouse.pallet.domain.enumeration.PalletHistoryEventType;
import com.warehouse.pallet.domain.enumeration.PalletStatus;
import com.warehouse.pallet.domain.model.PalletHistoryEntry;
import com.warehouse.pallet.domain.vo.PalletHistoryEventId;
import com.warehouse.pallet.domain.vo.UserId;
import com.warehouse.pallet.infrastructure.adapter.secondary.mapper.PalletTrackerRequestMapper;

import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class PalletTrackerServiceAdapterTest {

    private static final Path ROUTE_TRACKER_CONTRACT = Path.of(
            "../../RouteTrackerFlow/RouteTrackerFlowImpl/src/test/resources/events/pallet-changed.json");

    private static final String PALLET_ID = "5e1c0c0a-7f0f-4c0e-9d42-1f6f0f1f2a11";

    private final JsonMapper jsonMapper = JsonMapper.builder().configureForJackson2().build();

    @Mock
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Captor
    private ArgumentCaptor<Object> message;

    private PalletTrackerServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PalletTrackerServiceAdapter(kafkaTemplate, jsonMapper, new PalletTrackerRequestMapper(),
                "pallet.events");
    }

    @Test
    void shouldSendEventReadByRouteTrackerKeyedByPallet() throws IOException {
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        adapter.publish(entry());

        verify(kafkaTemplate).send(eq("pallet.events"), eq(PALLET_ID), message.capture());
        assertThat(jsonMapper.readTree((String) message.getValue()))
                .isEqualTo(jsonMapper.readTree(Files.readString(ROUTE_TRACKER_CONTRACT)));
    }

    @Test
    void shouldFailWhenBrokerRejectsEvent() {
        when(kafkaTemplate.send(any(), any(), any()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Broker is down")));

        assertThatThrownBy(() -> adapter.publish(entry())).isInstanceOf(IllegalStateException.class);
    }

    private PalletHistoryEntry entry() {
        return new PalletHistoryEntry(
                new PalletHistoryEventId(UUID.fromString("7ecaa82b-eda9-4b5d-ae9f-933f9adaee30")),
                new PalletId(PALLET_ID), new TenantId(3L), PalletHistoryEventType.STATUS_CHANGED,
                PalletStatus.IN_TRANSIT, Instant.parse("2026-12-25T11:00:00.123Z"),
                new UserId(4L, "warehouse.user"), new DepartmentId(30L), "LOADED -> IN_TRANSIT");
    }
}
