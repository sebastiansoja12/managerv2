package com.warehouse.auth.application.port.primary.result;

import com.warehouse.auth.domain.enumeration.ImpersonationConsentStatus;
import com.warehouse.auth.domain.model.ImpersonationConsent;

import java.time.Instant;

public record ImpersonationConsentView(ImpersonationConsent consent, ImpersonationConsentStatus status) {

    public static ImpersonationConsentView at(final ImpersonationConsent consent, final Instant now) {
        return new ImpersonationConsentView(consent, consent.statusAt(now));
    }
}
