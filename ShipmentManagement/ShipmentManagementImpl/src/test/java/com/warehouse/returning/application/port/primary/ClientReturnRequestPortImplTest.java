package com.warehouse.returning.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.ReturnStatus;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.application.port.secondary.OperatorReturnsServicePort;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.returning.domain.event.ClientReturnRegistered;
import com.warehouse.returning.domain.event.ReturnRequestCodeIssued;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.application.service.ReturnCreationService;
import com.warehouse.returning.application.service.ClientReturnRegistrar;
import com.warehouse.returning.application.service.ReturnRequestCodeIssuer;
import com.warehouse.returning.application.service.ReturnRequestCodeRedeemer;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.exception.ReturnRequestAlreadyRegisteredException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeRequestsExceededException;
import com.warehouse.returning.domain.model.ReturnRequestCode;
import com.warehouse.returning.domain.model.ReturnRequestCodeFactory;
import com.warehouse.returning.domain.model.ReturnableShipment;
import com.warehouse.returning.domain.service.ReturnRequestCodeValueGenerator;
import com.warehouse.returning.domain.vo.ClientReturnRequester;
import com.warehouse.returning.domain.vo.CreatedReturn;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;
import com.warehouse.returning.domain.vo.ReturnToken;

class ClientReturnRequestPortImplTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final OperatorId OPERATOR = new OperatorId(7L);
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("MGR-RET-1");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(5L);
    private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(6L);
    private static final DepartmentId DESTINATION = new DepartmentId(3L);
    private static final ReturnRequestCodeValue CODE = new ReturnRequestCodeValue("123456");
    private static final ReturnRequestCodePolicy POLICY =
            new ReturnRequestCodePolicy(Duration.ofMinutes(15), 5, 3, Duration.ofMinutes(30));

    private final ShipmentServicePort shipments = mock(ShipmentServicePort.class);
    private final OperatorReturnsServicePort operatorReturns = mock(OperatorReturnsServicePort.class);
    private final ReturnRequestCodeRepository codes = mock(ReturnRequestCodeRepository.class);
    private final DomainEventPublisher events = mock(DomainEventPublisher.class);
    private final ReturnCreationService returnCreation = mock(ReturnCreationService.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final ReturnRequestCodeFactory factory = new ReturnRequestCodeFactory(clock, POLICY,
            new ReturnRequestCodeValueGenerator() {
                @Override
                public ReturnRequestCodeValue generate() {
                    return CODE;
                }
            });
    private final ClientReturnRequestPortImpl port = new ClientReturnRequestPortImpl(shipments, operatorReturns,
            codes, new ReturnRequestCodeIssuer(codes, factory, POLICY, events, clock),
            new ClientReturnRegistrar(new ReturnRequestCodeRedeemer(codes, POLICY), returnCreation, shipments, events,
                    clock),
            new OperatorContext(), clock);

    @Test
    void shouldSendCodeToRecipientEmailOnFile() {
        givenOperatorAcceptsReturns();
        givenShipment(ShipmentStatus.DELIVERY);

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, " JAN@x.pl "));

        final ArgumentCaptor<ReturnRequestCode> code = ArgumentCaptor.forClass(ReturnRequestCode.class);
        verify(codes).save(code.capture());
        assertThat(code.getValue().state().email()).isEqualTo("jan@x.pl");
        assertThat(code.getValue().state().value()).isEqualTo(CODE);
        verify(events).publish(new ReturnRequestCodeIssued(shipment(ShipmentStatus.DELIVERY), code.getValue().state(),
                NOW));
    }

    @Test
    void shouldRevokeActiveCodeBeforeIssuingNewOne() {
        givenOperatorAcceptsReturns();
        givenShipment(ShipmentStatus.DELIVERY);
        final ReturnRequestCode previous = factory.issue(shipment(ShipmentStatus.DELIVERY), OPERATOR);
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(previous));

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "jan@x.pl"));

        assertThat(previous.isActive(NOW)).isFalse();
        verify(codes).save(previous);
    }

    @Test
    void shouldNotSendCodeForShipmentOfAnotherOperator() {
        givenOperatorAcceptsReturns();
        when(shipments.findForReturnRequest(OPERATOR, TRACKING_NUMBER)).thenReturn(Optional.empty());

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "jan@x.pl"));

        verifyNoInteractions(events, codes);
    }

    @Test
    void shouldNotSendCodeWhenEmailDoesNotMatch() {
        givenOperatorAcceptsReturns();
        givenShipment(ShipmentStatus.DELIVERY);

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "someone@else.pl"));

        verifyNoInteractions(events, codes);
    }

    @Test
    void shouldNotSendCodeWhenOperatorDisabledReturns() {
        when(operatorReturns.acceptsReturns(OPERATOR)).thenReturn(false);

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "jan@x.pl"));

        verifyNoInteractions(shipments, events, codes);
    }

    @Test
    void shouldNotSendCodeForNonReturnableShipment() {
        givenOperatorAcceptsReturns();
        givenShipment(ShipmentStatus.SENT);

        port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "jan@x.pl"));

        verifyNoInteractions(events, codes);
    }

    @Test
    void shouldRejectCodeRequestsOverLimit() {
        givenOperatorAcceptsReturns();
        givenShipment(ShipmentStatus.DELIVERY);
        when(codes.countIssuedSince(SHIPMENT_ID, NOW.minus(Duration.ofMinutes(30)))).thenReturn(3L);

        assertThatThrownBy(() -> port.requestCode(new RequestReturnCodeCommand(OPERATOR, TRACKING_NUMBER, "jan@x.pl")))
                .isInstanceOf(ReturnRequestCodeRequestsExceededException.class);
        verifyNoInteractions(events);
    }

    @Test
    void shouldCreateReturnInOperatorContextAndMailToken() {
        givenShipment(ShipmentStatus.DELIVERY);
        final ReturnRequestCode code = factory.issue(shipment(ShipmentStatus.DELIVERY), OPERATOR);
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(code));
        final AtomicReference<UsernameTenantPasswordAuthenticationToken> authentication = new AtomicReference<>();
        when(returnCreation.create(any(), eq(DESTINATION), eq(ClientReturnRequester.USER_ID),
                eq(ClientReturnRequester.REASON), eq(ReasonCode.DAMAGED))).thenAnswer(invocation -> {
            authentication.set((UsernameTenantPasswordAuthenticationToken)
                    SecurityContextHolder.getContext().getAuthentication());
            return List.of(new CreatedReturn(SHIPMENT_ID, RETURN_SHIPMENT_ID, new ReturnPackageId(10L),
                    ReturnStatus.CREATED, new ReturnToken("ABC123")));
        });
        when(shipments.getShipment(RETURN_SHIPMENT_ID)).thenReturn(new ReturnableShipment(RETURN_SHIPMENT_ID,
                new TrackingNumber("MGR-RET-2"), ShipmentStatus.CREATED, SHIPMENT_ID));

        final ClientReturnCreated created = port.confirm(
                new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER, CODE, ReasonCode.DAMAGED));

        assertThat(created).isEqualTo(new ClientReturnCreated(TRACKING_NUMBER, new TrackingNumber("MGR-RET-2"),
                new ReturnToken("ABC123")));
        assertThat(authentication.get().getOperatorId()).isEqualTo(OPERATOR);
        assertThat(authentication.get().getPrincipal()).isEqualTo(ClientReturnRequester.USER_ID);
        assertThat(authentication.get().getDepartmentId()).isEqualTo(DESTINATION);
        assertThat(code.isActive(NOW)).isFalse();
        verify(events).publish(new ClientReturnRegistered(shipment(ShipmentStatus.DELIVERY),
                new TrackingNumber("MGR-RET-2"), new ReturnToken("ABC123"), NOW));
    }

    @Test
    void shouldNotPublishWhenReturnCannotBeCreated() {
        givenShipment(ShipmentStatus.DELIVERY);
        final ReturnRequestCode code = factory.issue(shipment(ShipmentStatus.DELIVERY), OPERATOR);
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(code));
        when(returnCreation.create(any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("RTM unavailable"));

        assertThatThrownBy(() -> port.confirm(
                new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER, CODE, ReasonCode.NO_LONGER_NEEDED)))
                .isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(events);
    }

    @Test
    void shouldSaveFailedAttemptForWrongCode() {
        givenShipment(ShipmentStatus.DELIVERY);
        final ReturnRequestCode code = factory.issue(shipment(ShipmentStatus.DELIVERY), OPERATOR);
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(code));

        assertThatThrownBy(() -> port.confirm(new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER,
                new ReturnRequestCodeValue("000000"), ReasonCode.NO_LONGER_NEEDED)))
                .isInstanceOf(ReturnRequestCodeInvalidException.class);
        assertThat(code.state().failedAttempts()).isEqualTo(1);
        verify(codes).save(code);
        verifyNoInteractions(returnCreation);
    }

    @Test
    void shouldRejectReusedCode() {
        givenShipment(ShipmentStatus.DELIVERY);
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> port.confirm(
                new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER, CODE, ReasonCode.NO_LONGER_NEEDED)))
                .isInstanceOf(ReturnRequestCodeExpiredException.class);
        verifyNoInteractions(returnCreation);
    }

    @Test
    void shouldRejectConfirmationForUnknownShipment() {
        when(shipments.findForReturnRequest(OPERATOR, TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> port.confirm(
                new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER, CODE, ReasonCode.NO_LONGER_NEEDED)))
                .isInstanceOf(ReturnRequestCodeInvalidException.class);
    }

    @Test
    void shouldRejectConfirmationWhenShipmentWasAlreadyReturned() {
        givenShipment(ShipmentStatus.RETURN);

        assertThatThrownBy(() -> port.confirm(
                new ConfirmReturnRequestCommand(OPERATOR, TRACKING_NUMBER, CODE, ReasonCode.NO_LONGER_NEEDED)))
                .isInstanceOf(ReturnRequestAlreadyRegisteredException.class);
        verifyNoInteractions(returnCreation);
    }

    private void givenOperatorAcceptsReturns() {
        when(operatorReturns.acceptsReturns(OPERATOR)).thenReturn(true);
    }

    private void givenShipment(final ShipmentStatus status) {
        when(shipments.findForReturnRequest(OPERATOR, TRACKING_NUMBER)).thenReturn(Optional.of(shipment(status)));
    }

    private static ReturnRequestShipment shipment(final ShipmentStatus status) {
        return new ReturnRequestShipment(SHIPMENT_ID, TRACKING_NUMBER, status, "jan@x.pl", "Jan", "PL", DESTINATION);
    }
}
