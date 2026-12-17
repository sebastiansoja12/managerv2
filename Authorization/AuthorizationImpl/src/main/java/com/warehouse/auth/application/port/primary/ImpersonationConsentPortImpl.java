package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.application.port.secondary.ImpersonationConsentNotificationServicePort;
import com.warehouse.auth.application.port.secondary.ImpersonationConsentRepository;
import com.warehouse.auth.domain.enumeration.ImpersonationConsentStatus;
import com.warehouse.auth.domain.exception.ImpersonationConsentNotFoundException;
import com.warehouse.auth.domain.exception.ImpersonationConsentRequiredException;
import com.warehouse.auth.domain.model.ImpersonationConsent;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class ImpersonationConsentPortImpl implements ImpersonationConsentPort {

    private static final Logger log = LoggerFactory.getLogger(ImpersonationConsentPortImpl.class);

    private final ImpersonationConsentRepository repository;

    private final ImpersonationConsentNotificationServicePort notificationServicePort;

    private final Clock clock;

    public ImpersonationConsentPortImpl(final ImpersonationConsentRepository repository,
                                        final ImpersonationConsentNotificationServicePort notificationServicePort,
                                        final Clock clock) {
        this.repository = repository;
        this.notificationServicePort = notificationServicePort;
        this.clock = clock;
    }

    @Override
    public ImpersonationConsentView request(final PlatformOwnerId platformOwnerId,
                                            final String platformOwnerUsername,
                                            final OperatorId operatorId,
                                            final String reason) {
        final Instant now = Instant.now(clock);
        final Optional<ImpersonationConsent> open = repository.findLatest(platformOwnerId, operatorId)
                .filter(consent -> consent.isOpen(now));
        if (open.isPresent()) {
            return ImpersonationConsentView.at(open.get(), now);
        }
        final ImpersonationConsent consent = repository.save(ImpersonationConsent.request(operatorId, platformOwnerId,
                platformOwnerUsername, reason, now));
        log.info("Platform owner {} requested impersonation consent from operator {}", platformOwnerId.value(),
                operatorId.value());
        notificationServicePort.notifyConsentsChanged(operatorId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public Optional<ImpersonationConsentView> findLatest(final PlatformOwnerId platformOwnerId,
                                                         final OperatorId operatorId) {
        final Instant now = Instant.now(clock);
        return repository.findLatest(platformOwnerId, operatorId)
                .map(consent -> ImpersonationConsentView.at(consent, now));
    }

    @Override
    public List<ImpersonationConsentView> findPending(final OperatorId operatorId) {
        final Instant now = Instant.now(clock);
        return repository.findRecent(operatorId)
                .stream()
                .map(consent -> ImpersonationConsentView.at(consent, now))
                .filter(view -> view.status() == ImpersonationConsentStatus.PENDING)
                .toList();
    }

    @Override
    public List<ImpersonationConsentView> findActive(final OperatorId operatorId) {
        final Instant now = Instant.now(clock);
        return repository.findRecent(operatorId)
                .stream()
                .map(consent -> ImpersonationConsentView.at(consent, now))
                .filter(view -> view.status() == ImpersonationConsentStatus.APPROVED)
                .toList();
    }

    @Override
    public ImpersonationConsentView approve(final Long consentId,
                                            final OperatorId operatorId,
                                            final UserId userId,
                                            final String username,
                                            final int durationMinutes) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, operatorId)
                .approve(userId, username, durationMinutes, now));
        log.info("User {} approved impersonation consent {} for {} minutes", userId.value(), consentId, durationMinutes);
        notificationServicePort.notifyConsentsChanged(operatorId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsentView reject(final Long consentId,
                                           final OperatorId operatorId,
                                           final UserId userId,
                                           final String username) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, operatorId).reject(userId, username, now));
        log.info("User {} rejected impersonation consent {}", userId.value(), consentId);
        notificationServicePort.notifyConsentsChanged(operatorId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsentView revoke(final Long consentId,
                                           final OperatorId operatorId,
                                           final UserId userId,
                                           final String username) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, operatorId).revoke(userId, username, now));
        log.info("User {} revoked impersonation consent {}", userId.value(), consentId);
        notificationServicePort.notifyConsentsChanged(operatorId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsent requireGrant(final PlatformOwnerId platformOwnerId, final OperatorId operatorId) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.findLatest(platformOwnerId, operatorId)
                .orElseThrow(() -> new ImpersonationConsentRequiredException(ImpersonationConsentRequiredException.NONE));
        if (!consent.grantsAccess(now)) {
            throw new ImpersonationConsentRequiredException(consent.statusAt(now).name());
        }
        return consent;
    }

    @Override
    public boolean isGranted(final Long consentId, final PlatformOwnerId platformOwnerId, final OperatorId operatorId) {
        if (consentId == null || platformOwnerId == null || operatorId == null) {
            return false;
        }
        final Instant now = Instant.now(clock);
        return repository.findById(consentId)
                .filter(consent -> consent.belongsTo(platformOwnerId, operatorId))
                .filter(consent -> consent.grantsAccess(now))
                .isPresent();
    }

    private ImpersonationConsent load(final Long consentId, final OperatorId operatorId) {
        return repository.findById(consentId)
                .filter(consent -> consent.getOperatorId().equals(operatorId))
                .orElseThrow(() -> new ImpersonationConsentNotFoundException(consentId));
    }
}
