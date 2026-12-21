package com.warehouse.handovertoken.application.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.event.HandoverTokenIssued;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.model.HandoverTokenFactory;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.IssuedHandoverToken;

public class HandoverTokenService {

    private final HandoverTokenRepository handoverTokenRepository;
    private final HandoverTokenFactory handoverTokenFactory;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;
    private final HandoverTokenCodeHasher codeHasher;
    private final int maxFailedAttempts;

    public HandoverTokenService(final HandoverTokenRepository handoverTokenRepository,
                                final HandoverTokenFactory handoverTokenFactory,
                                final DomainEventPublisher domainEventPublisher,
                                final Clock clock,
                                final HandoverTokenCodeHasher codeHasher,
                                final int maxFailedAttempts) {
        this.handoverTokenRepository = handoverTokenRepository;
        this.handoverTokenFactory = handoverTokenFactory;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
        this.codeHasher = codeHasher;
        this.maxFailedAttempts = maxFailedAttempts;
    }

    @Transactional
    public void issue(final IssueHandoverTokenCommand command) {
        if (isObsolete(command)) {
            return;
        }
        revokePreviousToken(command);
        final IssuedHandoverToken issuedToken = handoverTokenFactory.create(command.requestId(), command.shipmentId(),
                command.operatorId(), command.requestedAt());
        final HandoverToken handoverToken = issuedToken.handoverToken();
        handoverTokenRepository.createOrUpdate(handoverToken);
        domainEventPublisher.publish(new HandoverTokenIssued(handoverToken.snapshot(), command.trackingNumber(),
                issuedToken.code(), command.recipient(), handoverToken.getCreatedAt()));
    }

    @Transactional
    public HandoverTokenVerification redeem(final RedeemHandoverTokenCommand command) {
        return handoverTokenRepository.findLatestByShipmentId(command.shipmentId(), command.operatorId())
                .filter(handoverToken -> !handoverToken.isRevoked())
                .map(handoverToken -> redeem(handoverToken, command))
                .orElse(HandoverTokenVerification.NOT_ISSUED);
    }

    private boolean isObsolete(final IssueHandoverTokenCommand command) {
        return handoverTokenRepository.existsByRequestId(command.requestId())
                || handoverTokenRepository.existsRequestedAfter(command.shipmentId(), command.operatorId(),
                        command.requestedAt())
                || handoverTokenFactory.isExpired(command.requestedAt());
    }

    private void revokePreviousToken(final IssueHandoverTokenCommand command) {
        handoverTokenRepository.findLatestByShipmentId(command.shipmentId(), command.operatorId())
                .ifPresent(previousToken -> {
                    previousToken.revoke(clock.instant(), RevocationReason.REISSUED);
                    handoverTokenRepository.createOrUpdate(previousToken);
                });
    }

    private HandoverTokenVerification redeem(final HandoverToken handoverToken,
                                             final RedeemHandoverTokenCommand command) {
        if (!command.hasCode()) {
            return HandoverTokenVerification.CODE_REQUIRED;
        }
        final Instant now = clock.instant();
        final String codeDigest = codeHasher.hash(command.shipmentId(), command.code());
        final HandoverTokenVerification verification = handoverToken.verify(codeDigest, now);
        if (HandoverTokenVerification.CONFIRMED.equals(verification)) {
            handoverToken.redeem(codeDigest, now, command.userId());
        } else if (HandoverTokenVerification.INVALID.equals(verification)) {
            handoverToken.registerFailedAttempt(now, maxFailedAttempts);
        }
        handoverTokenRepository.createOrUpdate(handoverToken);
        return verification;
    }
}
