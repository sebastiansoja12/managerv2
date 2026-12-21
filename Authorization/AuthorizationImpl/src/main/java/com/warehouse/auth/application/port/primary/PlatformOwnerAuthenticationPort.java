package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.domain.model.PlatformOwner;
import com.warehouse.auth.domain.vo.Impersonation;
import com.warehouse.auth.application.port.primary.result.ImpersonationSession;
import com.warehouse.auth.application.port.primary.command.LoginRequest;
import com.warehouse.auth.application.port.primary.result.PlatformOwnerAuthentication;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;

import java.util.Optional;

public interface PlatformOwnerAuthenticationPort {

    PlatformOwnerAuthentication login(final LoginRequest loginRequest);

    PlatformOwnerAuthentication refresh(final String refreshToken);

    void logout(final String refreshToken);

    Optional<PlatformOwner> authenticate(final String accessToken);

    PlatformOwner getPlatformOwner(final PlatformOwnerId platformOwnerId);

    boolean isActive(final PlatformOwnerId platformOwnerId);

    boolean isImpersonationActive(final Impersonation impersonation, final OperatorId operatorId);

    ImpersonationSession startImpersonation(final PlatformOwnerId platformOwnerId, final OperatorId operatorId);
}
