package com.warehouse.eventoutbox.consumption;

import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.EVENTS_TOPIC;
import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.record;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.mock;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.retrytopic.DefaultDestinationTopicProcessor;
import org.springframework.kafka.retrytopic.DefaultDestinationTopicResolver;
import org.springframework.kafka.retrytopic.DestinationTopic;
import org.springframework.kafka.retrytopic.DestinationTopicProcessor;
import org.springframework.kafka.support.converter.ConversionException;

import com.warehouse.eventoutbox.configuration.IntegrationEventRetryProperties;

import tools.jackson.databind.json.JsonMapper;

class IntegrationEventConversionFailureRoutingTest {

    private static final String GROUP = "routing-test";
    private static final String LISTENER_ID = "routing-listener";

    @Test
    void shouldRouteMalformedPayloadFromMainTopicToDeadLetterTopicAndNoFurther() {
        final IntegrationEventMessageConverter converter = new IntegrationEventMessageConverter(
                JsonMapper.builder().build(),
                new IntegrationEventTypeResolver(IntegrationEventConsumptionFixture::registry));
        final ConversionException failure = catchThrowableOfType(ConversionException.class,
                () -> converter.toMessage(record(EVENTS_TOPIC, "{not json", Map.of(
                        "ce_type", "test.shipment.status.changed", "eventVersion", "1")),
                        null, null, IntegrationEventConsumptionFixture.TestShipmentChanged.class));
        final DefaultDestinationTopicResolver resolver = resolver();

        final DestinationTopic fromMain = resolver.resolveDestinationTopic(LISTENER_ID, EVENTS_TOPIC, 1, failure, 0L);
        final DestinationTopic fromDeadLetter = resolver.resolveDestinationTopic(LISTENER_ID,
                fromMain.getDestinationName(), 1, failure, 0L);

        assertThat(failure).hasMessage("Failed to convert from JSON").hasCauseInstanceOf(
                tools.jackson.core.JacksonException.class);
        assertThat(fromMain.getDestinationName()).isEqualTo(EVENTS_TOPIC + IntegrationEventRetryTopics
                .deadLetterTopicSuffix(GROUP));
        assertThat(fromMain.isDltTopic()).isTrue();
        assertThat(fromDeadLetter.isNoOpsTopic()).isTrue();
    }

    private DefaultDestinationTopicResolver resolver() {
        final IntegrationEventRetryTopics retryTopics = new IntegrationEventRetryTopics(null,
                mock(KafkaOperations.class), new IntegrationEventRetryProperties(true, 4, Duration.ofSeconds(10), 6,
                Duration.ofMinutes(10)), (short) 1);
        final List<DestinationTopic.Properties> properties = retryTopics.configuration(GROUP, 1)
                .getDestinationTopicProperties();
        final DefaultDestinationTopicResolver resolver = new DefaultDestinationTopicResolver();
        final DestinationTopicProcessor processor = new DefaultDestinationTopicProcessor(resolver);
        final DestinationTopicProcessor.Context context = new DestinationTopicProcessor.Context(LISTENER_ID,
                properties);
        properties.forEach(destination -> processor.registerDestinationTopic(EVENTS_TOPIC,
                EVENTS_TOPIC + destination.suffix(), destination, context));
        processor.processRegisteredDestinations(topics -> {
        }, context);
        return resolver;
    }
}
