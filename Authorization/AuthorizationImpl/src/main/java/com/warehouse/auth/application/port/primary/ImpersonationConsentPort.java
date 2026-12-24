package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.domain.model.ImpersonationConsent;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;

import java.util.List;
import java.util.Optional;

public interface ImpersonationConsentPort {

    ImpersonationConsentView request(final PlatformOwnerId platformOwnerId,
                                     final String platformOwnerUsername,
                                     final TenantId tenantId,
                                     final String reason);

    Optional<ImpersonationConsentView> findLatest(final PlatformOwnerId platformOwnerId, final TenantId tenantId);

    List<ImpersonationConsentView> findPending(final TenantId tenantId);

    List<ImpersonationConsentView> findActive(final TenantId tenantId);

    ImpersonationConsentView approve(final Long consentId,
                                     final TenantId tenantId,
                                     final UserId userId,
                                     final String username,
                                     final int durationMinutes);

    ImpersonationConsentView reject(final Long consentId,
                                    final TenantId tenantId,
                                    final UserId userId,
                                    final String username);

    ImpersonationConsentView revoke(final Long consentId,
                                    final TenantId tenantId,
                                    final UserId userId,
                                    final String username);

    ImpersonationConsent requireGrant(final PlatformOwnerId platformOwnerId, final TenantId tenantId);

    boolean isGranted(final Long consentId, final PlatformOwnerId platformOwnerId, final TenantId tenantId);
}
