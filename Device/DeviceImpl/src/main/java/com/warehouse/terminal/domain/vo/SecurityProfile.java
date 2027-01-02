package com.warehouse.terminal.domain.vo;

import java.time.Instant;

public record SecurityProfile(
        Boolean biometricEnabled,
        String certificateFingerprint,
        Boolean compromised,
        Boolean encrypted,
        Integer failedLoginAttempts,
        Instant lastSecurityScanAt,
        Boolean screenLockEnabled,
        Boolean secureBootEnabled,
        String securityPolicyVersion,
        Boolean tamperDetected
) {

    public static SecurityProfile empty() {
        return new SecurityProfile(false, null, false, false, 0, null, false, false, null, false);
    }

    public SecurityProfile merge(final SecurityProfile changes) {
        return new SecurityProfile(
                changes.biometricEnabled != null ? changes.biometricEnabled : this.biometricEnabled,
                changes.certificateFingerprint != null ? changes.certificateFingerprint : this.certificateFingerprint,
                changes.compromised != null ? changes.compromised : this.compromised,
                changes.encrypted != null ? changes.encrypted : this.encrypted,
                changes.failedLoginAttempts != null ? changes.failedLoginAttempts : this.failedLoginAttempts,
                changes.lastSecurityScanAt != null ? changes.lastSecurityScanAt : this.lastSecurityScanAt,
                changes.screenLockEnabled != null ? changes.screenLockEnabled : this.screenLockEnabled,
                changes.secureBootEnabled != null ? changes.secureBootEnabled : this.secureBootEnabled,
                changes.securityPolicyVersion != null ? changes.securityPolicyVersion : this.securityPolicyVersion,
                changes.tamperDetected != null ? changes.tamperDetected : this.tamperDetected
        );
    }
}
