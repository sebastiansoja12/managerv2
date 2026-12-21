package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.domain.model.ImpersonationConsent;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;

import java.util.List;
import java.util.Optional;

public interface ImpersonationConsentPort {

    ImpersonationConsentView request(final PlatformOwnerId platformOwnerId,
                                     final String platformOwnerUsername,
                                     final OperatorId operatorId,
                                     final String reason);

    Optional<ImpersonationConsentView> findLatest(final PlatformOwnerId platformOwnerId, final OperatorId operatorId);

    List<ImpersonationConsentView> findPending(final OperatorId operatorId);

    List<ImpersonationConsentView> findActive(final OperatorId operatorId);

    ImpersonationConsentView approve(final Long consentId,
                                     final OperatorId operatorId,
                                     final UserId userId,
                                     final String username,
                                     final int durationMinutes);

    ImpersonationConsentView reject(final Long consentId,
                                    final OperatorId operatorId,
                                    final UserId userId,
                                    final String username);

    ImpersonationConsentView revoke(final Long consentId,
                                    final OperatorId operatorId,
                                    final UserId userId,
                                    final String username);

    ImpersonationConsent requireGrant(final PlatformOwnerId platformOwnerId, final OperatorId operatorId);

    boolean isGranted(final Long consentId, final PlatformOwnerId platformOwnerId, final OperatorId operatorId);
}
