package com.warehouse.returntoken.application.listener;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.returntoken.application.event.ReturnAuthorizedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenIssuedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenLockedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenRedeemedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenRevokedIntegrationEvent;
import com.warehouse.returntoken.domain.event.ReturnAuthorized;
import com.warehouse.returntoken.domain.event.ReturnTokenIssued;
import com.warehouse.returntoken.domain.event.ReturnTokenLocked;
import com.warehouse.returntoken.domain.event.ReturnTokenRedeemed;
import com.warehouse.returntoken.domain.event.ReturnTokenRevoked;
import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

@Component
public class ReturnTokenIntegrationEventTranslator {

    @IntegrationEventTranslation
    public ReturnTokenIssuedIntegrationEvent translate(final ReturnTokenIssued event) {
        final ReturnTokenSnapshot snapshot = event.getSnapshot();
        return new ReturnTokenIssuedIntegrationEvent(UUID.randomUUID(), snapshot.returnTokenId(),
                snapshot.shipmentId(), snapshot.departmentId(), snapshot.operatorId(), snapshot.expiresAt(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ReturnTokenRevokedIntegrationEvent translate(final ReturnTokenRevoked event) {
        final ReturnTokenSnapshot snapshot = event.getSnapshot();
        return new ReturnTokenRevokedIntegrationEvent(UUID.randomUUID(), snapshot.returnTokenId(),
                snapshot.shipmentId(), snapshot.departmentId(), snapshot.operatorId(),
                snapshot.revocationReason().name(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ReturnTokenLockedIntegrationEvent translate(final ReturnTokenLocked event) {
        final ReturnTokenSnapshot snapshot = event.getSnapshot();
        return new ReturnTokenLockedIntegrationEvent(UUID.randomUUID(), snapshot.returnTokenId(),
                snapshot.shipmentId(), snapshot.departmentId(), snapshot.operatorId(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ReturnTokenRedeemedIntegrationEvent translate(final ReturnTokenRedeemed event) {
        final ReturnTokenSnapshot snapshot = event.getSnapshot();
        return new ReturnTokenRedeemedIntegrationEvent(UUID.randomUUID(), snapshot.returnTokenId(),
                snapshot.shipmentId(), snapshot.departmentId(), snapshot.operatorId(), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ReturnAuthorizedIntegrationEvent translate(final ReturnAuthorized event) {
        final ReturnTokenSnapshot snapshot = event.getSnapshot();
        return new ReturnAuthorizedIntegrationEvent(UUID.randomUUID(), snapshot.returnTokenId(),
                snapshot.shipmentId(), snapshot.departmentId(), snapshot.operatorId(), snapshot.redeemedBy(),
                event.getTimestamp());
    }
}
