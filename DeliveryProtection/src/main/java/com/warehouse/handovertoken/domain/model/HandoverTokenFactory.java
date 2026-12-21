package com.warehouse.handovertoken.domain.model;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeGenerator;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
import com.warehouse.handovertoken.domain.vo.IssuedHandoverToken;

public class HandoverTokenFactory {

    private final Clock clock;
    private final Duration lifetime;
    private final HandoverTokenCodeGenerator codeGenerator;
    private final HandoverTokenCodeHasher codeHasher;

    public HandoverTokenFactory(final Clock clock,
                                final Duration lifetime,
                                final HandoverTokenCodeGenerator codeGenerator,
                                final HandoverTokenCodeHasher codeHasher) {
        this.clock = clock;
        this.lifetime = lifetime;
        this.codeGenerator = codeGenerator;
        this.codeHasher = codeHasher;
    }

    public boolean isExpired(final Instant requestedAt) {
        return !requestedAt.plus(lifetime).isAfter(clock.instant());
    }

    public IssuedHandoverToken create(final HandoverTokenRequestId requestId,
                                      final ShipmentId shipmentId,
                                      final OperatorId operatorId,
                                      final Instant requestedAt) {
        final HandoverTokenCode code = codeGenerator.generate();
        final HandoverToken handoverToken = HandoverToken.issue(requestId, shipmentId, operatorId,
                codeHasher.hash(shipmentId, code), requestedAt, requestedAt.plus(lifetime), clock.instant());
        return new IssuedHandoverToken(handoverToken, code);
    }
}
