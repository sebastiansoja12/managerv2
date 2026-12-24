package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.application.port.secondary.ImpersonationConsentNotificationServicePort;
import com.warehouse.auth.application.port.secondary.ImpersonationConsentRepository;
import com.warehouse.auth.domain.enumeration.ImpersonationConsentStatus;
import com.warehouse.auth.domain.exception.ImpersonationConsentNotFoundException;
import com.warehouse.auth.domain.exception.ImpersonationConsentRequiredException;
import com.warehouse.auth.domain.model.ImpersonationConsent;
import com.warehouse.commonassets.identificator.TenantId;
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
                                            final TenantId tenantId,
                                            final String reason) {
        final Instant now = Instant.now(clock);
        final Optional<ImpersonationConsent> open = repository.findLatest(platformOwnerId, tenantId)
                .filter(consent -> consent.isOpen(now));
        if (open.isPresent()) {
            return ImpersonationConsentView.at(open.get(), now);
        }
        final ImpersonationConsent consent = repository.save(ImpersonationConsent.request(tenantId, platformOwnerId,
                platformOwnerUsername, reason, now));
        log.info("Platform owner {} requested impersonation consent from tenant {}", platformOwnerId.value(),
                tenantId.value());
        notificationServicePort.notifyConsentsChanged(tenantId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public Optional<ImpersonationConsentView> findLatest(final PlatformOwnerId platformOwnerId,
                                                         final TenantId tenantId) {
        final Instant now = Instant.now(clock);
        return repository.findLatest(platformOwnerId, tenantId)
                .map(consent -> ImpersonationConsentView.at(consent, now));
    }

    @Override
    public List<ImpersonationConsentView> findPending(final TenantId tenantId) {
        final Instant now = Instant.now(clock);
        return repository.findRecent(tenantId)
                .stream()
                .map(consent -> ImpersonationConsentView.at(consent, now))
                .filter(view -> view.status() == ImpersonationConsentStatus.PENDING)
                .toList();
    }

    @Override
    public List<ImpersonationConsentView> findActive(final TenantId tenantId) {
        final Instant now = Instant.now(clock);
        return repository.findRecent(tenantId)
                .stream()
                .map(consent -> ImpersonationConsentView.at(consent, now))
                .filter(view -> view.status() == ImpersonationConsentStatus.APPROVED)
                .toList();
    }

    @Override
    public ImpersonationConsentView approve(final Long consentId,
                                            final TenantId tenantId,
                                            final UserId userId,
                                            final String username,
                                            final int durationMinutes) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, tenantId)
                .approve(userId, username, durationMinutes, now));
        log.info("User {} approved impersonation consent {} for {} minutes", userId.value(), consentId, durationMinutes);
        notificationServicePort.notifyConsentsChanged(tenantId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsentView reject(final Long consentId,
                                           final TenantId tenantId,
                                           final UserId userId,
                                           final String username) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, tenantId).reject(userId, username, now));
        log.info("User {} rejected impersonation consent {}", userId.value(), consentId);
        notificationServicePort.notifyConsentsChanged(tenantId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsentView revoke(final Long consentId,
                                           final TenantId tenantId,
                                           final UserId userId,
                                           final String username) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.save(load(consentId, tenantId).revoke(userId, username, now));
        log.info("User {} revoked impersonation consent {}", userId.value(), consentId);
        notificationServicePort.notifyConsentsChanged(tenantId);
        return ImpersonationConsentView.at(consent, now);
    }

    @Override
    public ImpersonationConsent requireGrant(final PlatformOwnerId platformOwnerId, final TenantId tenantId) {
        final Instant now = Instant.now(clock);
        final ImpersonationConsent consent = repository.findLatest(platformOwnerId, tenantId)
                .orElseThrow(() -> new ImpersonationConsentRequiredException(ImpersonationConsentRequiredException.NONE));
        if (!consent.grantsAccess(now)) {
            throw new ImpersonationConsentRequiredException(consent.statusAt(now).name());
        }
        return consent;
    }

    @Override
    public boolean isGranted(final Long consentId, final PlatformOwnerId platformOwnerId, final TenantId tenantId) {
        if (consentId == null || platformOwnerId == null || tenantId == null) {
            return false;
        }
        final Instant now = Instant.now(clock);
        return repository.findById(consentId)
                .filter(consent -> consent.belongsTo(platformOwnerId, tenantId))
                .filter(consent -> consent.grantsAccess(now))
                .isPresent();
    }

    private ImpersonationConsent load(final Long consentId, final TenantId tenantId) {
        return repository.findById(consentId)
                .filter(consent -> consent.getTenantId().equals(tenantId))
                .orElseThrow(() -> new ImpersonationConsentNotFoundException(consentId));
    }
}
