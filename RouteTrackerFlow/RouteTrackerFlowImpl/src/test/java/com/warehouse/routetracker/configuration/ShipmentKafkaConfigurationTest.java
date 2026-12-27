package com.warehouse.routetracker.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.mock.env.MockEnvironment;

import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.PalletKafkaListener;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.ShipmentKafkaListener;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.PalletChangedIntegrationEvent;
import com.warehouse.routetracker.infrastructure.adapter.primary.kafka.event.ShipmentChangedIntegrationEvent;

@ExtendWith(MockitoExtension.class)
class ShipmentKafkaConfigurationTest {

    @Mock
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Captor
    private ArgumentCaptor<ProducerRecord<Object, Object>> deadLetter;

    private final ShipmentKafkaConfiguration configuration = new ShipmentKafkaConfiguration();

    @Test
    void shouldSendFailedRecordToGroupDeadLetterTopic() {
        when(kafkaTemplate.send(ArgumentMatchers.<ProducerRecord<Object, Object>>any())).thenReturn(CompletableFuture.completedFuture(null));

        configuration.shipmentKafkaDeadLetterRecoverer(kafkaTemplate, "route-tracker-flow").accept(
                new ConsumerRecord<>("shipment.events", 2, 5L, "345678", "{\"payload\":null}"),
                new IllegalStateException("Cannot process"));

        verify(kafkaTemplate).send(deadLetter.capture());
        assertThat(deadLetter.getValue().topic()).isEqualTo("shipment.events.route-tracker-flow.dlt");
        assertThat(deadLetter.getValue().partition()).isNull();
        assertThat(deadLetter.getValue().key()).isEqualTo("345678");
        assertThat(deadLetter.getValue().value()).isEqualTo("{\"payload\":null}");
    }

    @Test
    void shouldReturnFailedReplayToDeadLetterTopicOfOriginalTopic() {
        when(kafkaTemplate.send(ArgumentMatchers.<ProducerRecord<Object, Object>>any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        configuration.shipmentKafkaDeadLetterRecoverer(kafkaTemplate, "route-tracker-flow").accept(
                new ConsumerRecord<>("shipment.events.route-tracker-flow.retry-0", 0, 5L, "345678", "{}"),
                new IllegalStateException("Cannot process"));

        verify(kafkaTemplate).send(deadLetter.capture());
        assertThat(deadLetter.getValue().topic()).isEqualTo("shipment.events.route-tracker-flow.dlt");
        assertThat(deadLetter.getValue().headers().headers(KafkaHeaders.DLT_ORIGINAL_TOPIC))
                .extracting(header -> new String(header.value(), StandardCharsets.UTF_8))
                .containsExactly("shipment.events");
    }

    @Test
    void shouldListenToTopicsUsedByDeadLetterReplay() throws NoSuchMethodException {
        final KafkaListener listener = ShipmentKafkaListener.class
                .getMethod("handle", ShipmentChangedIntegrationEvent.class).getAnnotation(KafkaListener.class);
        final MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.kafka.consumer.group-id", "route-tracker-flow");

        assertThat(Arrays.stream(listener.topics()).map(environment::resolveRequiredPlaceholders))
                .containsExactlyInAnyOrder("shipment.events", "shipment.created",
                        "shipment.events.route-tracker-flow.retry-0", "shipment.created.route-tracker-flow.retry-0");
    }

    @Test
    void shouldListenToPalletEventsAndTheirReplayTopic() throws NoSuchMethodException {
        final KafkaListener listener = PalletKafkaListener.class
                .getMethod("handle", PalletChangedIntegrationEvent.class).getAnnotation(KafkaListener.class);
        final MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.kafka.consumer.group-id", "route-tracker-flow");

        assertThat(Arrays.stream(listener.topics()).map(environment::resolveRequiredPlaceholders))
                .containsExactlyInAnyOrder("pallet.events", "pallet.events.route-tracker-flow.retry-0");
    }
}
