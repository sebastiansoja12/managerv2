package com.warehouse.process.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import org.springframework.context.SmartLifecycle;

import com.warehouse.process.application.port.primary.InFlightProcessPort;

class InFlightProcessSchedulerTest {

    private final InFlightProcessPort inFlightProcessPort = mock(InFlightProcessPort.class);

    private final InFlightProcessScheduler scheduler = new InFlightProcessScheduler(inFlightProcessPort,
            Duration.ofMillis(20));

    @AfterEach
    void tearDown() {
        if (scheduler.isRunning()) {
            scheduler.stop();
        }
    }

    @Test
    void shouldStoreAbandonedProcessesPeriodicallyWhileRunning() {
        scheduler.start();

        verify(inFlightProcessPort, timeout(5000).atLeast(2)).storeAbandoned();
        assertThat(scheduler.isRunning()).isTrue();
        verify(inFlightProcessPort, never()).storeAll();
    }

    @Test
    void shouldStoreAllProcessesAfterLastPeriodicRunWhenStopped() {
        scheduler.start();
        verify(inFlightProcessPort, timeout(5000).atLeastOnce()).storeAbandoned();

        scheduler.stop();

        final InOrder order = inOrder(inFlightProcessPort);
        order.verify(inFlightProcessPort, atLeast(1)).storeAbandoned();
        order.verify(inFlightProcessPort).storeAll();
        order.verifyNoMoreInteractions();
        assertThat(scheduler.isRunning()).isFalse();
    }

    @Test
    void shouldStopAfterComponentsWithDefaultPhase() {
        assertThat(scheduler.getPhase()).isLessThan(SmartLifecycle.DEFAULT_PHASE - 2048);
    }
}
