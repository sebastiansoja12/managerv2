package com.warehouse.routetracker.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import org.springframework.kafka.core.KafkaTemplate;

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
}
