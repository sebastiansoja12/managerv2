package com.warehouse.returning.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;

class ReturnRegistrationServiceTest {

    private static final Instant EXPIRES_AT = Instant.parse("2026-12-10T10:00:00Z");

    private final ReturnProcessingService returnProcessingService = mock(ReturnProcessingService.class);
    private final ReturnTokenServicePort returnTokenServicePort = mock(ReturnTokenServicePort.class);
    private final ReturnRegistrationService service = new ReturnRegistrationService(returnProcessingService,
            returnTokenServicePort);
    private final ReturnPackage returnPackage = ReturnProcessingFixture.awaitingReturnToken();
    private final List<ReturnPackage> returnPackages = List.of(returnPackage);
    private final IssuedReturnToken issuedToken = new IssuedReturnToken(returnPackage.getReturnShipmentId(),
            new ReturnToken("654321"), EXPIRES_AT);

    @Test
    void shouldIssueReturnTokensBeforeRegisteringReturns() {
        when(returnTokenServicePort.issue(returnPackages)).thenReturn(List.of(issuedToken));

        final List<IssuedReturnToken> issuedTokens = service.register(returnPackages);

        assertThat(issuedTokens).containsExactly(issuedToken);
        assertThat(returnPackage.getReturnToken()).isEqualTo(new ReturnToken("654321"));
        final InOrder order = inOrder(returnTokenServicePort, returnProcessingService);
        order.verify(returnTokenServicePort).issue(returnPackages);
        order.verify(returnProcessingService).registerAll(returnPackages);
        verify(returnTokenServicePort, never()).revoke(any());
    }

    @Test
    void shouldNotRegisterReturnsAndRevokeTokensWhenIssuanceFails() {
        when(returnTokenServicePort.issue(returnPackages))
                .thenThrow(new ReturnTokenIssuanceException("Delivery protection unavailable"));

        assertThatThrownBy(() -> service.register(returnPackages)).isInstanceOf(ReturnTokenIssuanceException.class);

        verifyNoInteractions(returnProcessingService);
        verify(returnTokenServicePort).revoke(List.of(returnPackage.getReturnShipmentId()));
    }

    @Test
    void shouldRollBackWhenNotEveryReturnReceivedToken() {
        when(returnTokenServicePort.issue(returnPackages)).thenReturn(List.of());

        assertThatThrownBy(() -> service.register(returnPackages)).isInstanceOf(ReturnTokenIssuanceException.class);

        verifyNoInteractions(returnProcessingService);
        verify(returnTokenServicePort).revoke(List.of(returnPackage.getReturnShipmentId()));
    }

    @Test
    void shouldRevokeIssuedTokensWhenRegistrationFails() {
        when(returnTokenServicePort.issue(returnPackages)).thenReturn(List.of(issuedToken));
        doThrow(new IllegalStateException("Database unavailable")).when(returnProcessingService)
                .registerAll(returnPackages);

        assertThatThrownBy(() -> service.register(returnPackages)).isInstanceOf(IllegalStateException.class);

        verify(returnTokenServicePort).revoke(List.of(returnPackage.getReturnShipmentId()));
    }

    @Test
    void shouldKeepOriginalFailureWhenCompensationFails() {
        final ReturnTokenIssuanceException failure = new ReturnTokenIssuanceException("Delivery protection down");
        final IllegalStateException compensationFailure = new IllegalStateException("Revocation failed");
        when(returnTokenServicePort.issue(returnPackages)).thenThrow(failure);
        doThrow(compensationFailure).when(returnTokenServicePort).revoke(any());

        assertThatThrownBy(() -> service.register(returnPackages)).isSameAs(failure);
        assertThat(failure.getSuppressed()).containsExactly(compensationFailure);
    }

    @Test
    void shouldRejectReturnWithoutReturnShipmentBeforeIssuingTokens() {
        final List<ReturnPackage> withoutReturnShipment = List.of(ReturnPackage.builder()
                .shipmentId(returnPackage.getShipmentId())
                .assignedDepartmentId(returnPackage.getAssignedDepartmentId())
                .build());

        assertThatThrownBy(() -> service.register(withoutReturnShipment))
                .isInstanceOf(ReturnTokenIssuanceException.class);

        verifyNoInteractions(returnTokenServicePort, returnProcessingService);
    }

    @Test
    void shouldNotCallDeliveryProtectionWhenThereIsNothingToRegister() {
        assertThat(service.register(List.of())).isEmpty();

        verifyNoInteractions(returnTokenServicePort, returnProcessingService);
    }
}
