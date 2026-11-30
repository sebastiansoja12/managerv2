package com.warehouse.eventoutbox.configuration;

import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.CREATED_TOPIC;
import static com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture.EVENTS_TOPIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.test.util.ReflectionTestUtils;

import com.warehouse.eventoutbox.consumption.IntegrationEventConsumptionFixture;

class IntegrationEventTopicConfigurationTest {

    private final IntegrationEventTopicConfiguration configuration = new IntegrationEventTopicConfiguration();

    @Test
    void shouldDeclareEveryRegisteredTopicWithDeadLetterTopicOfSamePartitionCount() {
        final IntegrationEventTopicProperties properties =
                new IntegrationEventTopicProperties(true, 1, (short) 1, Map.of(EVENTS_TOPIC, 3));

        final KafkaAdmin.NewTopics topics = this.configuration.integrationEventTopics(
                IntegrationEventConsumptionFixture.registry(), properties, ".DLT", "outbox.dead");

        final Collection<NewTopic> newTopics = ReflectionTestUtils.invokeMethod(topics, "getNewTopics");
        final Map<String, NewTopic> topicsByName = newTopics.stream()
                .collect(Collectors.toMap(NewTopic::name, Function.identity()));
        assertThat(topicsByName).containsOnlyKeys(EVENTS_TOPIC, EVENTS_TOPIC + ".DLT",
                CREATED_TOPIC, CREATED_TOPIC + ".DLT", "outbox.dead");
        assertThat(topicsByName.get(EVENTS_TOPIC).numPartitions()).isEqualTo(3);
        assertThat(topicsByName.get(EVENTS_TOPIC + ".DLT").numPartitions()).isEqualTo(3);
        assertThat(topicsByName.get(CREATED_TOPIC).numPartitions()).isEqualTo(1);
        assertThat(topicsByName.get(CREATED_TOPIC + ".DLT").numPartitions()).isEqualTo(1);
        assertThat(topicsByName.get("outbox.dead").numPartitions()).isEqualTo(1);
        assertThat(topicsByName.values()).extracting(NewTopic::replicationFactor).containsOnly((short) 1);
    }

    @Test
    void shouldRejectNonPositivePartitionCount() {
        assertThatThrownBy(() -> new IntegrationEventTopicProperties(true, 1, (short) 1, Map.of(EVENTS_TOPIC, 0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(EVENTS_TOPIC);
    }

    @Test
    void shouldFallBackToDefaultPartitionsWhenTopicHasNoOverride() {
        final IntegrationEventTopicProperties properties = new IntegrationEventTopicProperties(true, 2, (short) 1, null);

        assertThat(properties.partitionsOf(EVENTS_TOPIC)).isEqualTo(2);
    }

    @Test
    void shouldBindPartitionsOfDottedTopicNames() {
        final MapConfigurationPropertySource source = new MapConfigurationPropertySource(Map.of(
                "manager.events.topics.provision", "true",
                "manager.events.topics.partitions[shipment.events]", "3",
                "manager.events.topics.partitions[shipment.read-model.sync]", "2"));

        final IntegrationEventTopicProperties properties = new Binder(source)
                .bindOrCreate("manager.events.topics", IntegrationEventTopicProperties.class);

        assertThat(properties.provision()).isTrue();
        assertThat(properties.partitionsOf("shipment.events")).isEqualTo(3);
        assertThat(properties.partitionsOf("shipment.read-model.sync")).isEqualTo(2);
        assertThat(properties.partitionsOf("shipment.created")).isEqualTo(1);
        assertThat(properties.replicationFactor()).isEqualTo((short) 1);
    }
}
