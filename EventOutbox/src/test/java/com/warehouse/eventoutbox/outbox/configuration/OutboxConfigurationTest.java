package com.warehouse.eventoutbox.outbox.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import com.warehouse.eventoutbox.configuration.IntegrationEventTranslationConfiguration;
import com.warehouse.eventoutbox.configuration.SystemVariableConfiguration;
import com.warehouse.eventoutbox.integration.registry.IntegrationEventRegistry;
import com.warehouse.eventoutbox.outbox.application.service.OutboxPublicationMode;
import com.warehouse.eventoutbox.outbox.application.service.OutboxRelay;
import com.warehouse.eventoutbox.outbox.domain.enumeration.OutboxPublisher;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.primary.OutboxCleanupScheduler;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.primary.OutboxRelayScheduler;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.eventoutbox.system.SystemVariables;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class OutboxConfigurationTest {

    @SuppressWarnings("unchecked")
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(IntegrationEventTranslationConfiguration.class, SystemVariableConfiguration.class,
                    OutboxConfiguration.class)
            .withBean(OutboxEventJpaRepository.class, () -> mock(OutboxEventJpaRepository.class))
            .withBean(IntegrationEventRegistry.class, IntegrationEventRegistry::new)
            .withBean(ObjectMapper.class, () -> JsonMapper.builder().build())
            .withBean(JdbcTemplate.class, () -> mock(JdbcTemplate.class))
            .withBean(KafkaTemplate.class, () -> mock(KafkaTemplate.class))
            .withBean(PlatformTransactionManager.class, () -> mock(PlatformTransactionManager.class))
            .withPropertyValues("manager.events.outbox.enabled=true", "manager.events.outbox.relay.enabled=true");

    @Test
    void shouldStartRelayWhenDebeziumIsDisabled() {
        this.contextRunner.run(context -> {
            assertThat(context).hasSingleBean(OutboxRelay.class);
            assertThat(context).hasSingleBean(OutboxRelayScheduler.class);
            assertThat(context).hasSingleBean(OutboxCleanupScheduler.class);
        });
    }

    @Test
    void shouldKeepRelayRunningWhenDebeziumIsDefaultSoPendingRowsAreDrainedAfterSwitch() {
        this.contextRunner
                .withPropertyValues("manager.events.outbox.debezium.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(OutboxRelayScheduler.class);
                    assertThat(context.getBean(OutboxPublicationMode.class).current()).isEqualTo(OutboxPublisher.DEBEZIUM);
                });
    }

    @Test
    void shouldSwitchPublisherWhenSystemVariableChanges() {
        this.contextRunner.run(context -> {
            final OutboxPublicationMode mode = context.getBean(OutboxPublicationMode.class);
            assertThat(mode.current()).isEqualTo(OutboxPublisher.RELAY);

            context.getBean(SystemVariables.class).apply(new SystemVariableKey(OutboxSystemVariables.PUBLISHER_KEY), "DEBEZIUM");
            assertThat(mode.changeDataCapture()).isTrue();

            context.getBean(SystemVariables.class).apply(new SystemVariableKey(OutboxSystemVariables.PUBLISHER_KEY), "relay");
            assertThat(mode.current()).isEqualTo(OutboxPublisher.RELAY);
        });
    }

    @Test
    void shouldNotCleanUpWhenThisServiceDoesNotPublish() {
        this.contextRunner
                .withPropertyValues("manager.events.outbox.relay.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(OutboxRelayScheduler.class);
                    assertThat(context).doesNotHaveBean(OutboxCleanupScheduler.class);
                });
    }
}
