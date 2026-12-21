package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.CODE_HASHER;
import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.LIFETIME;
import static com.warehouse.returntoken.ReturnTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokenCommand;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenLookupCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.service.ReturnTokenService;
import com.warehouse.returntoken.domain.enumeration.DeliveryStatus;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenLookupOutcome;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.event.ReturnAuthorized;
import com.warehouse.returntoken.domain.event.ReturnTokenIssued;
import com.warehouse.returntoken.domain.event.ReturnTokenLocked;
import com.warehouse.returntoken.domain.event.ReturnTokenRedeemed;
import com.warehouse.returntoken.domain.event.ReturnTokenRevoked;
import com.warehouse.returntoken.domain.exception.ReturnTokenNotFoundException;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookup;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookupPolicy;

class ReturnTokenServiceTest {

    private static final ReturnTokenLookupPolicy LOOKUP_POLICY = new ReturnTokenLookupPolicy(5,
            Duration.ofMinutes(15));
    private static final DeviceId DEVICE_ID = new DeviceId("TL:1");
    private static final DeviceId OTHER_DEVICE_ID = new DeviceId("TL:2");

    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final InMemoryReturnTokenRepository returnTokenRepository = new InMemoryReturnTokenRepository();
    private final InMemoryReturnTokenLookupFailureRepository lookupFailureRepository =
            new InMemoryReturnTokenLookupFailureRepository();
    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    private final ReturnTokenService returnTokenService = new ReturnTokenService(returnTokenRepository,
            new ReturnTokenFactory(clock, LIFETIME, new ReturnTokenCodeGenerator(), CODE_HASHER), CODE_HASHER,
            publishedEvents::add, clock, MAX_FAILED_ATTEMPTS, lookupFailureRepository, LOOKUP_POLICY);

    @Test
    void shouldReturnCodeAndStoreOnlyDigestWhenSigning() {
        final ReturnPackageResponse response = sign();

        assertThat(response.code().value()).matches("\\d{6}");
        assertThat(response.returnToken().getTokenDigest()).isEqualTo(CODE_HASHER.hash(response.code()));
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenIssued.class);
    }

    @Test
    void shouldIssueCodeUniqueWithinDepartment() {
        final Deque<String> codes = new ArrayDeque<>(List.of(CODE.value(), OTHER_CODE.value()));
        final ReturnTokenService service = new ReturnTokenService(returnTokenRepository,
                new ReturnTokenFactory(clock, LIFETIME, new ReturnTokenCodeGenerator() {
                    @Override
                    public ReturnTokenCode generate() {
                        return new ReturnTokenCode(codes.poll());
                    }
                }, CODE_HASHER), CODE_HASHER, publishedEvents::add, clock, MAX_FAILED_ATTEMPTS,
                lookupFailureRepository, LOOKUP_POLICY);
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued(OTHER_SHIPMENT_ID, CODE, NOW.plusSeconds(60)));

        final ReturnPackageResponse response = service.sign(
                new ReturnPackageRequest(SHIPMENT_ID, DEPARTMENT_ID, DeliveryStatus.RETURN, false), OPERATOR_ID,
                USER_ID);

        assertThat(response.returnToken().getTokenDigest()).isEqualTo(CODE_HASHER.hash(OTHER_CODE));
    }

    @Test
    void shouldRevokePreviousActiveTokenWhenSigningAgain() {
        final ReturnPackageResponse first = sign();

        final ReturnPackageResponse second = sign();

        assertThat(first.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.REVOKED);
        assertThat(first.returnToken().getRevocationReason()).isEqualTo(RevocationReason.REISSUED);
        assertThat(first.returnToken().getRevokedBy()).isEqualTo(USER_ID);
        assertThat(second.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(returnTokenRepository.all())
                .filteredOn(returnToken -> ReturnTokenStatus.ISSUED.equals(returnToken.getStatus()))
                .hasSize(1);
        assertThat(publishedEventTypes())
                .containsExactly(ReturnTokenIssued.class, ReturnTokenRevoked.class, ReturnTokenIssued.class);
    }

    @Test
    void shouldReturnActiveTokenForShipment() {
        final ReturnPackageResponse signed = sign();

        final ReturnToken returnToken = returnTokenService.findByShipmentId(SHIPMENT_ID, OPERATOR_ID);

        assertThat(returnToken.getReturnTokenId()).isEqualTo(signed.returnToken().getReturnTokenId());
        assertThat(returnToken.getExpiresAt()).isEqualTo(NOW.plus(LIFETIME));
    }

    @Test
    void shouldThrowWhenShipmentHasNoActiveToken() {
        assertThatThrownBy(() -> returnTokenService.findByShipmentId(SHIPMENT_ID, OPERATOR_ID))
                .isInstanceOf(ReturnTokenNotFoundException.class);
    }

    @Test
    void shouldBeValidForIssuedToken() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());

        final ReturnTokenVerification verification = returnTokenService.verify(command(CODE, OPERATOR_ID));

        assertThat(verification).isEqualTo(ReturnTokenVerification.VALID);
    }

    @Test
    void shouldBeInvalidWhenTokenBelongsToAnotherOperator() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());

        final ReturnTokenVerification verification = returnTokenService.verify(
                command(CODE, new OperatorId(99L)));

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
    }

    @Test
    void shouldCountFailedAttemptForWrongCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenVerification verification = returnTokenService.verify(command(OTHER_CODE, OPERATOR_ID));

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
        assertThat(returnToken.getFailedAttempts()).isEqualTo(1);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldLockTokenAndPublishLockedEventAfterMaxFailedAttempts() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        for (int attempt = 0; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            returnTokenService.verify(command(OTHER_CODE, OPERATOR_ID));
        }

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.LOCKED);
        assertThat(returnTokenService.verify(command(CODE, OPERATOR_ID))).isEqualTo(ReturnTokenVerification.LOCKED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenLocked.class);
    }

    @Test
    void shouldConsumeTokenAndPublishRedeemedEventWhenRedeemed() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        returnTokenService.redeem(command(CODE, OPERATOR_ID));

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        assertThat(returnToken.getRedeemedBy()).isEqualTo(USER_ID);
        assertThat(returnTokenService.verify(command(CODE, OPERATOR_ID))).isEqualTo(ReturnTokenVerification.CONSUMED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenRedeemed.class, ReturnAuthorized.class);
    }

    @Test
    void shouldCountFailedAttemptWhenRedeemingWrongCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenCodeCommand wrongCodeCommand = command(OTHER_CODE, OPERATOR_ID);

        assertThatThrownBy(() -> returnTokenService.redeem(wrongCodeCommand))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.INVALID);
        assertThat(returnToken.getFailedAttempts()).isEqualTo(1);
    }

    @Test
    void shouldRejectRedemptionWhenShipmentHasNoToken() {
        final ReturnTokenCodeCommand command = command(CODE, OPERATOR_ID);

        assertThatThrownBy(() -> returnTokenService.redeem(command))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.INVALID);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldIssueCodeForEveryRequestedReturn() {
        final List<ReturnPackageResponse> responses = returnTokenService.issueAll(new IssueReturnTokensCommand(List.of(
                new IssueReturnTokenCommand(SHIPMENT_ID, DEPARTMENT_ID),
                new IssueReturnTokenCommand(OTHER_SHIPMENT_ID, DEPARTMENT_ID)), OPERATOR_ID, USER_ID));

        assertThat(responses).extracting(ReturnPackageResponse::shipmentId)
                .containsExactly(SHIPMENT_ID, OTHER_SHIPMENT_ID);
        assertThat(responses).extracting(response -> response.code().value())
                .allMatch(code -> code.matches("\\d{6}"));
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenIssued.class, ReturnTokenIssued.class);
    }

    @Test
    void shouldRevokeActiveTokensAsCompensation() {
        final ReturnPackageResponse signed = sign();
        publishedEvents.clear();

        returnTokenService.revokeAll(new RevokeReturnTokensCommand(List.of(SHIPMENT_ID, OTHER_SHIPMENT_ID),
                OPERATOR_ID, USER_ID));

        assertThat(signed.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.REVOKED);
        assertThat(signed.returnToken().getRevocationReason()).isEqualTo(RevocationReason.COMPENSATED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenRevoked.class);
    }

    @Test
    void shouldIgnoreRepeatedCompensation() {
        sign();
        final RevokeReturnTokensCommand command = new RevokeReturnTokensCommand(List.of(SHIPMENT_ID), OPERATOR_ID,
                USER_ID);
        returnTokenService.revokeAll(command);
        publishedEvents.clear();

        returnTokenService.revokeAll(command);

        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldFindActiveTokenInCallerDepartment() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.FOUND);
        assertThat(lookup.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(returnToken.getFailedAttempts()).isZero();
        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(lookupFailureRepository.all()).isEmpty();
    }

    @Test
    void shouldNotFindTokenFromOtherDepartment() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());

        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, new DepartmentId(99L),
                USER_ID, DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.NOT_FOUND);
        assertThat(lookup.shipmentId()).isNull();
        assertThat(lookupFailureRepository.all()).containsExactly(
                new InMemoryReturnTokenLookupFailureRepository.Failure(USER_ID, DEVICE_ID, OPERATOR_ID, NOW));
    }

    @Test
    void shouldNotFindExpiredTokenWithoutCountingFailure() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued(SHIPMENT_ID, CODE, NOW));

        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.NOT_FOUND);
        assertThat(lookup.shipmentId()).isNull();
        assertThat(lookupFailureRepository.all()).isEmpty();
    }

    @Test
    void shouldRecordFailureByUserOnlyWhenDeviceIsBlank() {
        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, DEPARTMENT_ID, USER_ID, new DeviceId(" ")));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.NOT_FOUND);
        assertThat(lookupFailureRepository.all()).containsExactly(
                new InMemoryReturnTokenLookupFailureRepository.Failure(USER_ID, null, OPERATOR_ID, NOW));
    }

    @Test
    void shouldReportAlreadyRedeemedWithoutCountingFailure() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.redeem(SHIPMENT_ID, ReturnTokenFixture.digest(CODE), NOW, USER_ID);
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.ALREADY_REDEEMED);
        assertThat(lookup.shipmentId()).isNull();
        assertThat(lookupFailureRepository.all()).isEmpty();
    }

    @Test
    void shouldRefuseAfterFiveFailuresByUser() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());
        recordFailures(5, USER_ID, OTHER_DEVICE_ID, NOW.minusSeconds(60));

        final ReturnTokenLookup lookup = lookupWithoutHashing(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.TOO_MANY_ATTEMPTS);
        assertThat(lookupFailureRepository.all()).hasSize(5);
    }

    @Test
    void shouldRefuseAfterFiveFailuresByDevice() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());
        recordFailures(5, new UserId(99L), DEVICE_ID, NOW.minusSeconds(60));

        final ReturnTokenLookup lookup = lookupWithoutHashing(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.TOO_MANY_ATTEMPTS);
        assertThat(lookupFailureRepository.all()).hasSize(5);
    }

    @Test
    void shouldForgetFailuresOlderThanWindow() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());
        recordFailures(5, USER_ID, DEVICE_ID, NOW.minus(Duration.ofMinutes(16)));

        final ReturnTokenLookup lookup = returnTokenService.lookup(lookupCommand(CODE, DEPARTMENT_ID, USER_ID,
                DEVICE_ID));

        assertThat(lookup.outcome()).isEqualTo(ReturnTokenLookupOutcome.FOUND);
    }

    private void recordFailures(final int count, final UserId userId, final DeviceId deviceId,
                                final Instant failedAt) {
        for (int index = 0; index < count; index++) {
            lookupFailureRepository.record(userId, deviceId, OPERATOR_ID, failedAt);
        }
    }

    private ReturnTokenLookup lookupWithoutHashing(final ReturnTokenLookupCommand command) {
        final ReturnTokenService service = new ReturnTokenService(returnTokenRepository,
                new ReturnTokenFactory(clock, LIFETIME, new ReturnTokenCodeGenerator(), CODE_HASHER),
                code -> {
                    throw new AssertionError("Code must not be checked");
                }, publishedEvents::add, clock, MAX_FAILED_ATTEMPTS, lookupFailureRepository, LOOKUP_POLICY);
        return service.lookup(command);
    }

    private ReturnTokenLookupCommand lookupCommand(final ReturnTokenCode code, final DepartmentId departmentId,
                                                   final UserId userId, final DeviceId deviceId) {
        return new ReturnTokenLookupCommand(code, departmentId, OPERATOR_ID, userId, deviceId);
    }

    private ReturnPackageResponse sign() {
        return returnTokenService.sign(new ReturnPackageRequest(SHIPMENT_ID, DEPARTMENT_ID, null, false),
                OPERATOR_ID, USER_ID);
    }

    private List<Class<?>> publishedEventTypes() {
        return publishedEvents.stream()
                .<Class<?>>map(Object::getClass)
                .toList();
    }

    private ReturnTokenCodeCommand command(final ReturnTokenCode code, final OperatorId operatorId) {
        return new ReturnTokenCodeCommand(SHIPMENT_ID, code, operatorId, USER_ID);
    }
}
