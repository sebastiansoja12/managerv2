package com.warehouse.eventoutbox.consumption;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.eventoutbox.configuration.IntegrationEventListenerConfiguration;
import com.warehouse.eventoutbox.configuration.IntegrationEventRetryConfiguration;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.exception.NonRetryableIntegrationEventException;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.kafka.KafkaEventHeaders;

import tools.jackson.databind.json.JsonMapper;

@Testcontainers
@DirtiesContext
@SpringBootTest(classes = IntegrationEventRetryKafkaIntegrationTest.TestApplication.class, properties = {
        "spring.application.name=retry-test",
        "spring.kafka.consumer.auto-offset-reset=earliest",
        "manager.events.consumer.retry.max-attempts=3",
        "manager.events.consumer.retry.initial-delay=1s",
        "manager.events.consumer.retry.multiplier=1",
        "manager.events.consumer.retry.max-delay=1s"
})
class IntegrationEventRetryKafkaIntegrationTest {

    static final String TOPIC = "test.retry.events";
    static final String FLAKY_GROUP = "retry-test-flaky";
    static final String BYSTANDER_GROUP = "retry-test-bystander";
    static final Duration TIMEOUT = Duration.ofSeconds(60);

    @Container
    static final ConfluentKafkaContainer KAFKA = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.6.1");

    @DynamicPropertySource
    static void kafka(final DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private FlakyListener flakyListener;

    @Autowired
    private BystanderListener bystanderListener;

    @Test
    void shouldRetryOnGroupRetryTopicUntilListenerSucceedsWithoutRedeliveringToOtherGroups() throws Exception {
        final String id = send(Map.of(), "temporary");

        await(() -> this.flakyListener.succeeded.containsKey(id));

        assertThat(this.flakyListener.attempts.get(id)).hasValue(3);
        Thread.sleep(2000);
        assertThat(this.bystanderListener.received.get(id)).hasValue(1);
    }

    @Test
    void shouldSendNonRetryableFailureStraightToGroupDeadLetterTopic() throws Exception {
        final String id = send(Map.of(), "invalid");

        final ConsumerRecord<String, String> deadLetter = deadLetter(TOPIC + ".retry-test-flaky.dlt", id);

        assertThat(this.flakyListener.attempts.get(id)).hasValue(1);
        assertThat(new String(deadLetter.headers().lastHeader(KafkaEventHeaders.CE_TYPE).value(), StandardCharsets.UTF_8))
                .isEqualTo("test.retry.happened");
    }

    @Test
    void shouldDeliverRecordReplayedToFirstRetryTopicOnlyToItsGroup() throws Exception {
        final String id = send(IntegrationEventRetryTopics.firstRetryTopic(TOPIC, BYSTANDER_GROUP), Map.of(), "ok");

        await(() -> this.bystanderListener.received.containsKey(id));
        Thread.sleep(2000);

        assertThat(this.flakyListener.attempts).doesNotContainKey(id);
        assertThat(this.bystanderListener.received.get(id)).hasValue(1);
    }

    private String send(final Map<String, String> headers, final String mode) throws Exception {
        return send(TOPIC, headers, mode);
    }

    private String send(final String topic, final Map<String, String> headers, final String mode) throws Exception {
        final String id = UUID.randomUUID().toString();
        final ProducerRecord<String, String> record = new ProducerRecord<>(topic, id,
                "{\"id\":\"" + id + "\",\"mode\":\"" + mode + "\"}");
        record.headers().add(KafkaEventHeaders.CE_TYPE, "test.retry.happened".getBytes(StandardCharsets.UTF_8));
        headers.forEach((name, value) -> record.headers().add(name, value.getBytes(StandardCharsets.UTF_8)));
        this.kafkaTemplate.send(record).get();
        return id;
    }

    private static ConsumerRecord<String, String> deadLetter(final String topic, final String id) {
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "dlt-reader-" + id,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"),
                new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(topic));
            final long deadline = System.nanoTime() + TIMEOUT.toNanos();
            while (System.nanoTime() < deadline) {
                for (final ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (id.equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No dead letter for " + id + " on " + topic);
    }

    private static void await(final java.util.function.BooleanSupplier condition) throws InterruptedException {
        final long deadline = System.nanoTime() + TIMEOUT.toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() > deadline) {
                throw new AssertionError("Condition not met within " + TIMEOUT);
            }
            Thread.sleep(200);
        }
    }

    @IntegrationEventType(value = "test.retry.happened", version = 1, topic = TOPIC)
    public record RetryTestEvent(String id, String mode) implements IntegrationEvent {

        @JsonCreator
        public RetryTestEvent(@JsonProperty("id") final String id, @JsonProperty("mode") final String mode) {
            this.id = id;
            this.mode = mode;
        }
    }

    public static class FlakyListener {

        final Map<String, AtomicInteger> attempts = new ConcurrentHashMap<>();
        final Map<String, Boolean> succeeded = new ConcurrentHashMap<>();

        @IntegrationEventListener(group = FLAKY_GROUP)
        public void on(final RetryTestEvent event) {
            final int attempt = this.attempts.computeIfAbsent(event.id(), ignored -> new AtomicInteger()).incrementAndGet();
            if ("invalid".equals(event.mode())) {
                throw new NonRetryableIntegrationEventException("invalid event " + event.id());
            }
            if ("temporary".equals(event.mode()) && attempt < 3) {
                throw new IllegalStateException("temporary failure " + attempt);
            }
            this.succeeded.put(event.id(), true);
        }
    }

    public static class BystanderListener {

        final Map<String, AtomicInteger> received = new ConcurrentHashMap<>();

        @IntegrationEventListener(group = BYSTANDER_GROUP)
        public void on(final RetryTestEvent event) {
            this.received.computeIfAbsent(event.id(), ignored -> new AtomicInteger()).incrementAndGet();
        }
    }

    @SpringBootConfiguration
    @EnableKafka
    @ImportAutoConfiguration(KafkaAutoConfiguration.class)
    @Import({IntegrationEventListenerConfiguration.class, IntegrationEventRetryConfiguration.class})
    static class TestApplication {

        @Bean
        IntegrationEventRegistry integrationEventRegistry() {
            final IntegrationEventRegistry registry = new IntegrationEventRegistry();
            registry.register(RetryTestEvent.class);
            return registry;
        }

        @Bean
        JsonMapper jsonMapper() {
            return JsonMapper.builder().build();
        }

        @Bean
        RecordMessageConverter integrationEventRecordMessageConverter(
                final JsonMapper jsonMapper, final ObjectProvider<IntegrationEventRegistry> registry) {
            return new IntegrationEventMessageConverter(jsonMapper, new IntegrationEventTypeResolver(registry::getIfAvailable));
        }

        @Bean
        FlakyListener flakyListener() {
            return new FlakyListener();
        }

        @Bean
        BystanderListener bystanderListener() {
            return new BystanderListener();
        }
    }
}
