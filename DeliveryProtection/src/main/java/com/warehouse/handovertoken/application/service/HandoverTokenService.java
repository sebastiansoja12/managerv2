package com.warehouse.handovertoken.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.event.HandoverTokenIssued;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.model.HandoverTokenFactory;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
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
        if (handoverTokenRepository.existsByRequestId(command.requestId())) {
            return;
        }
        final Optional<HandoverToken> latest = handoverTokenRepository.findLatestByShipmentId(command.shipmentId(),
                command.operatorId());
        if (latest.filter(handoverToken -> handoverToken.getRequestedAt().isAfter(command.requestedAt()))
                .isPresent()) {
            return;
        }
        handoverTokenFactory.create(command.requestId(), command.shipmentId(), command.operatorId(),
                        command.requestedAt())
                .ifPresent(issuedHandoverToken -> {
                    final Instant now = clock.instant();
                    latest.ifPresent(previousToken -> {
                        previousToken.revoke(now, RevocationReason.REISSUED);
                        handoverTokenRepository.createOrUpdate(previousToken);
                    });
                    save(issuedHandoverToken, command, now);
                });
    }

    @Transactional
    public HandoverTokenVerification redeem(final RedeemHandoverTokenCommand command) {
        return handoverTokenRepository.findLatestByShipmentId(command.shipmentId(), command.operatorId())
                .filter(handoverToken -> !HandoverTokenStatus.REVOKED.equals(handoverToken.getStatus()))
                .map(handoverToken -> redeem(handoverToken, command))
                .orElse(HandoverTokenVerification.NOT_ISSUED);
    }

    private HandoverTokenVerification redeem(final HandoverToken handoverToken,
                                             final RedeemHandoverTokenCommand command) {
        final HandoverTokenCode code = command.code();
        if (code == null || code.value() == null || code.value().isBlank()) {
            return HandoverTokenVerification.CODE_REQUIRED;
        }
        final Instant now = clock.instant();
        final String codeDigest = codeHasher.hash(command.shipmentId(), code);
        final HandoverTokenVerification verification = handoverToken.verify(codeDigest, now);
        switch (verification) {
            case CONFIRMED -> {
                handoverToken.redeem(codeDigest, now, command.userId());
                handoverTokenRepository.createOrUpdate(handoverToken);
            }
            case INVALID -> {
                handoverToken.registerFailedAttempt(now, maxFailedAttempts);
                handoverTokenRepository.createOrUpdate(handoverToken);
            }
            default -> {
            }
        }
        return verification;
    }

    private void save(final IssuedHandoverToken issuedHandoverToken, final IssueHandoverTokenCommand command,
                      final Instant now) {
        handoverTokenRepository.createOrUpdate(issuedHandoverToken.handoverToken());
        domainEventPublisher.publish(new HandoverTokenIssued(issuedHandoverToken.handoverToken().snapshot(),
                command.trackingNumber(), issuedHandoverToken.code(), command.recipient(), now));
    }
}
