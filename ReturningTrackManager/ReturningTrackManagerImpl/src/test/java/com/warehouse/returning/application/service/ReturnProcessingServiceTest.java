package com.warehouse.returning.application.service;

import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.event.ReturnPackageCompleted;
import com.warehouse.returning.domain.event.ReturnPackageProcessingStarted;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.event.ReturnPackageChanged;
import com.warehouse.returning.domain.vo.ShipmentId;
import java.util.Optional;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.*;
import com.warehouse.returning.domain.exception.StatusChangeException;
import static org.mockito.Mockito.*;

class ReturnProcessingServiceTest {
    private static final OperatorId OPERATOR = new OperatorId(7L);
    private final ReturnRepository repository = mock(ReturnRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final ReturnTokenServicePort returnTokenServicePort = mock(ReturnTokenServicePort.class);
    private final ReturnProcessingService service = new ReturnProcessingService(repository, events,
            returnTokenServicePort);

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"CREATED", "PROCESSING"})
    void shouldAssignReturnToAnotherUserAndPublishChange(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(repository.findById(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        service.assign(returning.getReturnPackageId(), new UserId(42L), OPERATOR);

        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        final ArgumentCaptor<ReturnPackageChanged> event = ArgumentCaptor.forClass(ReturnPackageChanged.class);
        order.verify(events).publishEvent(event.capture());
        assertEquals(new UserId(42L), returning.getAssignedTo());
        assertEquals(new UserId(42L), event.getValue().getSnapshot().assignedTo());
        assertEquals(status, event.getValue().getSnapshot().returnStatus());
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"COMPLETED", "CANCELLED"})
    void shouldRejectAssigningFinishedReturn(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(repository.findById(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);
        final ReturnPackageId returnPackageId = returning.getReturnPackageId();
        final UserId assignee = new UserId(42L);

        assertThrows(StatusChangeException.class, () -> service.assign(returnPackageId, assignee, OPERATOR));

        assertEquals(new UserId(11L), returning.getAssignedTo());
        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldRejectAssigningWithoutAssignee() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        when(repository.findById(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        final ReturnPackageId returnPackageId = returning.getReturnPackageId();

        assertThrows(StatusChangeException.class, () -> service.assign(returnPackageId, null, OPERATOR));

        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldPersistProcessingBeforePublishingEvent() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);

        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        service.startProcessing(returning.getReturnPackageId(), OPERATOR);

        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        final ArgumentCaptor<ReturnPackageProcessingStarted> event = ArgumentCaptor.forClass(ReturnPackageProcessingStarted.class);
        order.verify(events).publishEvent(event.capture());
        verify(events, times(1)).publishEvent(any(Object.class));
        verify(repository, times(1)).createOrUpdate(any());
        assertEquals(ReturnStatus.PROCESSING, event.getValue().getSnapshot().returnStatus());
        assertEquals(returning.getReturnPackageId(), event.getValue().getSnapshot().returnPackageId());
        assertEquals(returning.getAssignedDepartmentId(), event.getValue().getSnapshot().assignedDepartmentId());
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"PROCESSING", "COMPLETED", "CANCELLED"})
    void shouldRejectProcessingWhenReturnIsNotCreated(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        assertThrows(StatusChangeException.class, () -> service.startProcessing(returning.getReturnPackageId(), OPERATOR));

        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldNotPublishWhenPersistenceFails() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);
        doThrow(new IllegalStateException("Database unavailable")).when(repository).createOrUpdate(returning);

        assertThrows(IllegalStateException.class, () -> service.startProcessing(returning.getReturnPackageId(), OPERATOR));
        verifyNoInteractions(events);
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"CREATED", "PROCESSING"})
    void shouldPersistCancellationAndPublishOnce(final ReturnStatus initialStatus) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(initialStatus);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        service.cancel(returning.getReturnPackageId(), OPERATOR);
        service.cancel(returning.getReturnPackageId(), OPERATOR);

        assertEquals(ReturnStatus.CANCELLED, returning.getReturnStatus());
        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        order.verify(events).publishEvent(any(com.warehouse.returning.domain.event.ReturnPackageCanceled.class));
        verify(events, times(1)).publishEvent(any(Object.class));
        verify(repository, times(1)).createOrUpdate(any());
    }

    @Test
    void shouldRejectCancellationOfCompletedReturn() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.COMPLETED);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        assertThrows(StatusChangeException.class, () -> service.cancel(returning.getReturnPackageId(), OPERATOR));

        verifyNoInteractions(events);
        verify(repository, never()).createOrUpdate(any());
    }

    @Test
    void shouldNotPublishCancellationWhenPersistenceFails() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.PROCESSING);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);
        doThrow(new IllegalStateException("Database unavailable")).when(repository).createOrUpdate(returning);

        assertThrows(IllegalStateException.class, () -> service.cancel(returning.getReturnPackageId(), OPERATOR));

        verifyNoInteractions(events);
    }

    @Test
    void shouldPersistCompletionBeforePublishingEvent() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.PROCESSING);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        service.complete(returning.getReturnPackageId(), OPERATOR);

        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        final ArgumentCaptor<ReturnPackageCompleted> event = ArgumentCaptor.forClass(ReturnPackageCompleted.class);
        order.verify(events).publishEvent(event.capture());
        assertEquals(ReturnStatus.COMPLETED, event.getValue().getSnapshot().returnStatus());
        assertEquals(returning.getShipmentId(), event.getValue().getSnapshot().shipmentId());
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"CREATED", "COMPLETED", "CANCELLED"})
    void shouldRejectCompletionWhenReturnIsNotProcessing(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(repository.findForProcessing(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        assertThrows(StatusChangeException.class, () -> service.complete(returning.getReturnPackageId(), OPERATOR));

        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldPersistRegisteredReturnBeforePublishingCreatedEvent() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);

        service.register(returning);

        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        order.verify(events).publishEvent(any(com.warehouse.returning.domain.event.ReturnPackageCreated.class));
    }

    @Test
    void shouldPublishChangeWhenReasonCodeChanges() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        when(repository.findById(returning.getReturnPackageId(), OPERATOR)).thenReturn(returning);

        service.changeReasonCode(returning.getReturnPackageId(), ReasonCode.WRONG_ITEM, OPERATOR);

        assertEquals(ReasonCode.WRONG_ITEM, returning.getReasonCode());
        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        order.verify(events).publishEvent(any(com.warehouse.returning.domain.event.ReturnPackageChanged.class));
    }

    @Test
    void shouldLookUpReturnOnlyWithinCallersOperator() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        final OperatorId otherOperator = new OperatorId(8L);
        when(repository.findForProcessing(returning.getReturnPackageId(), otherOperator))
                .thenThrow(new com.warehouse.returning.infrastructure.adapter.secondary.exception.ReturnPackageNotFoundException());

        assertThrows(com.warehouse.returning.infrastructure.adapter.secondary.exception.ReturnPackageNotFoundException.class,
                () -> service.complete(returning.getReturnPackageId(), otherOperator));

        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldStartProcessingWhenReturnIsAuthorized() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        when(repository.findLatestByReturnShipmentIdAndOperatorId(returning.getReturnShipmentId(), OPERATOR))
                .thenReturn(Optional.of(returning));

        service.authorize(returning.getReturnShipmentId(), OPERATOR);

        assertEquals(ReturnStatus.PROCESSING, returning.getReturnStatus());
        final InOrder order = inOrder(repository, events);
        order.verify(repository).createOrUpdate(returning);
        order.verify(events).publishEvent(any(ReturnPackageProcessingStarted.class));
    }

    @Test
    void shouldAuthorizeReturnFoundByReturnShipment() {
        final ReturnPackage returning = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        final ShipmentId returnShipmentId = returning.getReturnShipmentId();
        when(repository.findLatestByReturnShipmentIdAndOperatorId(returnShipmentId, OPERATOR))
                .thenReturn(Optional.of(returning));

        service.authorize(returnShipmentId, OPERATOR);

        assertEquals(ReturnStatus.PROCESSING, returning.getReturnStatus());
        verify(repository, never()).findLatestByShipmentIdAndOperatorId(any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = ReturnStatus.class, names = {"PROCESSING", "COMPLETED", "CANCELLED"})
    void shouldIgnoreAuthorizationWhenReturnAlreadyLeftCreatedState(final ReturnStatus status) {
        final ReturnPackage returning = ReturnProcessingFixture.returning(status);
        when(repository.findLatestByReturnShipmentIdAndOperatorId(returning.getReturnShipmentId(), OPERATOR))
                .thenReturn(Optional.of(returning));

        service.authorize(returning.getReturnShipmentId(), OPERATOR);

        assertEquals(status, returning.getReturnStatus());
        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }

    @Test
    void shouldIgnoreAuthorizationForShipmentWithoutReturn() {
        when(repository.findLatestByReturnShipmentIdAndOperatorId(new ShipmentId(1L), OPERATOR))
                .thenReturn(Optional.empty());

        service.authorize(new ShipmentId(1L), OPERATOR);

        verify(repository, never()).createOrUpdate(any());
        verifyNoInteractions(events);
    }
}
