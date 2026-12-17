package com.warehouse.auth.infrastructure.adapter.primary.consent;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.domain.model.ImpersonationConsent;

import java.time.Instant;

public record ImpersonationConsentResponse(Long id,
                                           Long operatorId,
                                           Long platformOwnerId,
                                           String platformOwnerUsername,
                                           String reason,
                                           String status,
                                           Instant requestedAt,
                                           Instant requestExpiresAt,
                                           String decidedByUsername,
                                           Instant decidedAt,
                                           Instant accessExpiresAt) {

    public static ImpersonationConsentResponse from(final ImpersonationConsentView view) {
        final ImpersonationConsent consent = view.consent();
        return new ImpersonationConsentResponse(consent.getId(), consent.getOperatorId().value(),
                consent.getPlatformOwnerId().value(), consent.getPlatformOwnerUsername(), consent.getReason(),
                view.status().name(), consent.getRequestedAt(), consent.getRequestExpiresAt(),
                consent.getDecidedByUsername(), consent.getDecidedAt(), consent.getAccessExpiresAt());
    }
}
