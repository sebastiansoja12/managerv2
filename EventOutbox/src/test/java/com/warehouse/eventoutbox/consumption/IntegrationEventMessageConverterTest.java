package com.warehouse.eventoutbox.consumption;

import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.EVENTS_TOPIC;
import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.record;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.KafkaNull;
import org.springframework.kafka.support.converter.ConversionException;
import org.springframework.kafka.support.mapping.DefaultJacksonJavaTypeMapper;
import org.springframework.kafka.support.mapping.JacksonJavaTypeMapper;

import com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.TestShipmentChanged;
import com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.TestShipmentDestinationChanged;
import com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.TestShipmentStatusChanged;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class IntegrationEventMessageConverterTest {

    private static final String PAYLOAD = "{\"shipmentNumber\":\"SH-1\"}";

    private final IntegrationEventRegistry registry = IntegrationEventConsumptionFixture.registry();
    private final IntegrationEventMessageConverter converter = new IntegrationEventMessageConverter(
            JsonMapper.builder().build(), new IntegrationEventTypeResolver(() -> this.registry));

    private final IntegrationEventMessageConverter converterWithTypeIdPrecedence = typeIdConverter();

    @Test
    void shouldConvertToRegisteredClassWhenTypeIdNamesUnknownClass() {
        final Object payload = this.converterWithTypeIdPrecedence.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of(
                "__TypeId__", "com.warehouse.other.service.MissingEvent",
                "ce_type", "test.shipment.status.changed", "eventVersion", "1")),
                null, null, TestShipmentChanged.class).getPayload();

        assertThat(payload).isExactlyInstanceOf(TestShipmentStatusChanged.class);
        assertThat(((TestShipmentChanged) payload).getShipmentNumber()).isEqualTo("SH-1");
    }

    @Test
    void shouldStillUseTypeIdWhenNoEventTypeHeaderIsPresent() {
        final Object payload = this.converterWithTypeIdPrecedence.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of(
                "__TypeId__", TestShipmentStatusChanged.class.getName())),
                null, null, TestShipmentChanged.class).getPayload();

        assertThat(payload).isExactlyInstanceOf(TestShipmentStatusChanged.class);
    }

    @Test
    void shouldDeserializeSubclassForBaseTypeWithTypeIdPrecedence() {
        final Object payload = this.converterWithTypeIdPrecedence.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of(
                "__TypeId__", TestShipmentChanged.class.getName(),
                "ce_type", "test.shipment.destination.changed")),
                null, null, TestShipmentChanged.class).getPayload();

        assertThat(payload).isExactlyInstanceOf(TestShipmentDestinationChanged.class);
    }

    @Test
    void shouldConvertNullPayloadToNullAsBefore() {
        final ConsumerRecord<String, String> tombstone = new ConsumerRecord<>(EVENTS_TOPIC, 0, 0L, "SH-1", null);
        tombstone.headers().add("ce_type", "test.shipment.changed".getBytes(StandardCharsets.UTF_8));

        final Object payload = this.converterWithTypeIdPrecedence.toMessage(tombstone, null, null,
                TestShipmentChanged.class).getPayload();

        assertThat(payload).isSameAs(KafkaNull.INSTANCE);
    }

    @Test
    void shouldThrowConversionExceptionWithJacksonCauseForMalformedPayload() {
        final ConversionException failure = catchThrowableOfType(ConversionException.class,
                () -> this.converterWithTypeIdPrecedence.toMessage(record(EVENTS_TOPIC,
                        "{\"shipmentNumber\":\"secret-value\" broken", Map.of(
                        "__TypeId__", "com.warehouse.other.service.MissingEvent",
                        "ce_type", "test.shipment.status.changed")), null, null, TestShipmentChanged.class));

        assertThat(failure).hasMessage("Failed to convert from JSON").hasCauseInstanceOf(JacksonException.class);
        assertThat(failure.toString()).doesNotContain("secret-value");
        assertThat(failure.getCause().toString()).doesNotContain("secret-value");
    }

    private IntegrationEventMessageConverter typeIdConverter() {
        final IntegrationEventMessageConverter converter = new IntegrationEventMessageConverter(
                JsonMapper.builder().build(), new IntegrationEventTypeResolver(() -> this.registry));
        final DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.setTypePrecedence(JacksonJavaTypeMapper.TypePrecedence.TYPE_ID);
        typeMapper.addTrustedPackages("com.warehouse.*");
        converter.setTypeMapper(typeMapper);
        return converter;
    }

    @Test
    void shouldDeserializeSubclassDeclaredInHeaderWhenListenerExpectsBaseType() {
        final Object payload = this.converter.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of(
                "ce_type", "test.shipment.destination.changed", "eventVersion", "1")),
                null, null, TestShipmentChanged.class).getPayload();

        assertThat(payload).isInstanceOf(TestShipmentDestinationChanged.class);
        assertThat(((TestShipmentChanged) payload).getShipmentNumber()).isEqualTo("SH-1");
    }

    @Test
    void shouldDeserializeToParameterTypeWhenRecordHasNoTypeHeaders() {
        final Object payload = this.converter.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of()),
                null, null, TestShipmentStatusChanged.class).getPayload();

        assertThat(payload).isExactlyInstanceOf(TestShipmentStatusChanged.class);
    }

    @Test
    void shouldIgnoreHeaderTypeThatIsNotAssignableToParameter() {
        final Object payload = this.converter.toMessage(record(EVENTS_TOPIC, PAYLOAD, Map.of(
                "ce_type", "test.shipment.destination.changed")),
                null, null, TestShipmentStatusChanged.class).getPayload();

        assertThat(payload).isExactlyInstanceOf(TestShipmentStatusChanged.class);
    }
}
