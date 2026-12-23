package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.secondary.OperatorSessionRepository;
import com.warehouse.commonassets.identificator.TenantId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;

public class OperatorSessionPortImpl implements OperatorSessionPort {

    private static final Logger log = LoggerFactory.getLogger(OperatorSessionPortImpl.class);

    private final OperatorSessionRepository operatorSessionRepository;

    private final Clock clock;

    public OperatorSessionPortImpl(final OperatorSessionRepository operatorSessionRepository, final Clock clock) {
        this.operatorSessionRepository = operatorSessionRepository;
        this.clock = clock;
    }

    @Override
    public long countActiveSessions(final TenantId operatorId) {
        return operatorSessionRepository.countActiveRefreshTokens(operatorId, Instant.now(clock));
    }

    @Override
    public void revokeSessions(final TenantId operatorId) {
        final Instant revokedAt = Instant.now(clock);
        operatorSessionRepository.markSessionsRevoked(operatorId, revokedAt);
        final int deletedTokens = operatorSessionRepository.deleteRefreshTokens(operatorId);
        log.info("Revoked sessions of operator {}: {} refresh tokens removed", operatorId.value(), deletedTokens);
    }
}
