package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnConsumedEventEntity;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnProcessingStateEntity;

@ExtendWith(MockitoExtension.class)
class ReturnConsumedEventServiceAdapterTest {

    private static final ReturnPackageId RETURN_PACKAGE_ID = new ReturnPackageId(123L);
    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");

    @Mock
    private OperatorFilteredRepository<ReturnProcessingStateEntity> states;
    @Mock
    private OperatorFilteredRepository<ReturnConsumedEventEntity> consumedEvents;
    @Mock(answer = Answers.RETURNS_SELF)
    private Criteria<ReturnProcessingStateEntity> stateCriteria;
    @Mock(answer = Answers.RETURNS_SELF)
    private Criteria<ReturnConsumedEventEntity> consumedCriteria;

    private ReturnConsumedEventServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ReturnConsumedEventServiceAdapter(states, consumedEvents, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldLockExistingStateAndReportCancellation() {
        final ReturnProcessingStateEntity state = new ReturnProcessingStateEntity(RETURN_PACKAGE_ID);
        state.cancel();
        when(states.createCriteria(ReturnProcessingStateEntity.class)).thenReturn(stateCriteria);
        when(stateCriteria.one()).thenReturn(Optional.of(state));

        assertThat(adapter.lockAndCheckCancelled(RETURN_PACKAGE_ID)).isTrue();

        verify(stateCriteria).eq("returnPackageId.value", 123L);
        verify(stateCriteria).lockForUpdate();
        verify(states, never()).create(any());
    }

    @Test
    void shouldCreateActiveStateWhenReturnIsSeenForTheFirstTime() {
        when(states.createCriteria(ReturnProcessingStateEntity.class)).thenReturn(stateCriteria);
        when(stateCriteria.one()).thenReturn(Optional.empty());
        when(states.updateAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(adapter.lockAndCheckCancelled(RETURN_PACKAGE_ID)).isFalse();

        final ArgumentCaptor<ReturnProcessingStateEntity> created = ArgumentCaptor.forClass(ReturnProcessingStateEntity.class);
        verify(states).updateAndFlush(created.capture());
        assertThat(created.getValue().isCancelled()).isFalse();
    }

    @Test
    void shouldMarkLockedStateCancelled() {
        final ReturnProcessingStateEntity state = new ReturnProcessingStateEntity(RETURN_PACKAGE_ID);
        when(states.createCriteria(ReturnProcessingStateEntity.class)).thenReturn(stateCriteria);
        when(stateCriteria.one()).thenReturn(Optional.of(state));

        adapter.markCancelled(RETURN_PACKAGE_ID);

        assertThat(state.isCancelled()).isTrue();
        verify(states).update(state);
    }

    @Test
    void shouldConsumeNewEvent() {
        final UUID eventId = UUID.randomUUID();
        when(consumedEvents.createCriteria(ReturnConsumedEventEntity.class)).thenReturn(consumedCriteria);
        when(consumedCriteria.count()).thenReturn(0L);

        assertThat(adapter.tryConsume(eventId)).isTrue();

        verify(consumedCriteria).eq("eventId", eventId);
        final ArgumentCaptor<ReturnConsumedEventEntity> created = ArgumentCaptor.forClass(ReturnConsumedEventEntity.class);
        verify(consumedEvents).create(created.capture());
        assertThat(created.getValue().getEventId()).isEqualTo(eventId);
        assertThat(created.getValue().getConsumedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldNotConsumeEventTwice() {
        final UUID eventId = UUID.randomUUID();
        when(consumedEvents.createCriteria(ReturnConsumedEventEntity.class)).thenReturn(consumedCriteria);
        when(consumedCriteria.count()).thenReturn(1L);

        assertThat(adapter.tryConsume(eventId)).isFalse();

        verify(consumedEvents, never()).create(any());
    }
}
