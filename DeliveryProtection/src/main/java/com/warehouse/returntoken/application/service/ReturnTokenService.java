package com.warehouse.returntoken.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.domain.enumeration.DeliveryStatus;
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
import com.warehouse.returntoken.domain.service.ReturnTokenCodeHasher;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.IssuedReturnToken;

public class ReturnTokenService {

    private final ReturnTokenRepository returnTokenRepository;
    private final ReturnTokenFactory returnTokenFactory;
    private final ReturnTokenCodeHasher codeHasher;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;
    private final int maxFailedAttempts;

    public ReturnTokenService(final ReturnTokenRepository returnTokenRepository,
                              final ReturnTokenFactory returnTokenFactory,
                              final ReturnTokenCodeHasher codeHasher,
                              final DomainEventPublisher domainEventPublisher,
                              final Clock clock,
                              final int maxFailedAttempts) {
        this.returnTokenRepository = returnTokenRepository;
        this.returnTokenFactory = returnTokenFactory;
        this.codeHasher = codeHasher;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
        this.maxFailedAttempts = maxFailedAttempts;
    }

    @Transactional
    public ReturnPackageResponse sign(final ReturnPackageRequest returnPackageRequest,
                                      final OperatorId operatorId,
                                      final UserId userId) {
        return issue(returnPackageRequest, operatorId, userId);
    }

    @Transactional
    public List<ReturnPackageResponse> issueAll(final IssueReturnTokensCommand command) {
        return command.returns()
                .stream()
                .map(returnTokenIssue -> issue(new ReturnPackageRequest(returnTokenIssue.shipmentId(),
                        returnTokenIssue.departmentId(), DeliveryStatus.RETURN, false), command.operatorId(),
                        command.issuedBy()))
                .toList();
    }

    private ReturnPackageResponse issue(final ReturnPackageRequest returnPackageRequest,
                                        final OperatorId operatorId,
                                        final UserId userId) {
        final ShipmentId shipmentId = returnPackageRequest.shipmentId();
        final Instant now = clock.instant();
        returnTokenRepository.findActiveByShipmentId(shipmentId, operatorId)
                .ifPresent(previousToken -> {
                    previousToken.revoke(now, RevocationReason.REISSUED, userId);
                    returnTokenRepository.createOrUpdate(previousToken);
                    domainEventPublisher.publish(new ReturnTokenRevoked(previousToken.snapshot(), now));
                });
        final IssuedReturnToken issuedReturnToken = returnTokenFactory.create(shipmentId,
                returnPackageRequest.departmentId(), operatorId, userId);
        final ReturnToken returnToken = issuedReturnToken.returnToken();
        returnTokenRepository.createOrUpdate(returnToken);
        domainEventPublisher.publish(new ReturnTokenIssued(returnToken.snapshot(), returnToken.getCreatedAt()));
        return new ReturnPackageResponse(shipmentId, returnToken, issuedReturnToken.code());
    }

    @Transactional
    public void revokeAll(final RevokeReturnTokensCommand command) {
        final Instant now = clock.instant();
        command.shipmentIds().forEach(shipmentId -> returnTokenRepository
                .findActiveByShipmentId(shipmentId, command.operatorId())
                .ifPresent(returnToken -> {
                    returnToken.revoke(now, RevocationReason.COMPENSATED, command.revokedBy());
                    returnTokenRepository.createOrUpdate(returnToken);
                    domainEventPublisher.publish(new ReturnTokenRevoked(returnToken.snapshot(), now));
                }));
    }

    @Transactional(readOnly = true)
    public ReturnToken findByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return returnTokenRepository.findActiveByShipmentId(shipmentId, operatorId)
                .orElseThrow(() -> new ReturnTokenNotFoundException("Return token not found"));
    }

    @Transactional
    public ReturnTokenVerification verify(final ReturnTokenCodeCommand command) {
        final Instant now = clock.instant();
        final String codeDigest = codeHasher.hash(command.code());
        return returnTokenRepository.findLatestByShipmentId(command.shipmentId(), command.operatorId())
                .map(returnToken -> verifyAndRegisterAttempt(returnToken, command.shipmentId(), codeDigest, now))
                .orElse(ReturnTokenVerification.INVALID);
    }

    @Transactional(noRollbackFor = ReturnTokenRedemptionException.class)
    public void redeem(final ReturnTokenCodeCommand command) {
        final Instant now = clock.instant();
        final String codeDigest = codeHasher.hash(command.code());
        final ReturnToken returnToken = returnTokenRepository
                .findLatestByShipmentId(command.shipmentId(), command.operatorId())
                .orElseThrow(() -> new ReturnTokenRedemptionException(ReturnTokenVerification.INVALID));
        final ReturnTokenVerification verification = verifyAndRegisterAttempt(returnToken, command.shipmentId(),
                codeDigest, now);
        if (!ReturnTokenVerification.VALID.equals(verification)) {
            throw new ReturnTokenRedemptionException(verification);
        }
        returnToken.redeem(command.shipmentId(), codeDigest, now, command.userId());
        returnTokenRepository.createOrUpdate(returnToken);
        domainEventPublisher.publish(new ReturnTokenRedeemed(returnToken.snapshot(), now));
        domainEventPublisher.publish(new ReturnAuthorized(returnToken.snapshot(), now));
    }

    private ReturnTokenVerification verifyAndRegisterAttempt(final ReturnToken returnToken,
                                                             final ShipmentId shipmentId,
                                                             final String codeDigest,
                                                             final Instant now) {
        final ReturnTokenVerification verification = returnToken.verify(shipmentId, codeDigest, now);
        if (!ReturnTokenVerification.INVALID.equals(verification)) {
            return verification;
        }
        returnToken.registerFailedAttempt(now, maxFailedAttempts);
        returnTokenRepository.createOrUpdate(returnToken);
        if (ReturnTokenStatus.LOCKED.equals(returnToken.getStatus())) {
            domainEventPublisher.publish(new ReturnTokenLocked(returnToken.snapshot(), now));
        }
        return verification;
    }
}
