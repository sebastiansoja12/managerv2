package com.warehouse.handovertoken;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.TrackingNumber;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.HandoverRecipient;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;

public final class HandoverTokenFixture {

    public static final Instant REQUESTED_AT = Instant.parse("2026-12-13T10:00:00Z");
    public static final Duration LIFETIME = Duration.ofHours(24);
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final String DIGEST = "D";
    public static final String OTHER_DIGEST = "X";
    public static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    public static final OperatorId OPERATOR_ID = new OperatorId(7L);
    public static final UserId USER_ID = new UserId(11L);
    public static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-1");
    public static final HandoverRecipient RECIPIENT = new HandoverRecipient("recipient@example.com", "Anna", "PL");
    public static final HandoverTokenCodeHasher CODE_HASHER = (shipmentId, code) -> "digest-" + shipmentId.value()
            + ":" + code.value();

    private HandoverTokenFixture() {
    }

    public static HandoverToken issued() {
        return issued(REQUESTED_AT);
    }

    public static HandoverToken issued(final Instant requestedAt) {
        return HandoverToken.rehydrate(new HandoverTokenState(HandoverTokenId.nextId(),
                new HandoverTokenRequestId(UUID.randomUUID()), SHIPMENT_ID, OPERATOR_ID, DIGEST,
                HandoverTokenStatus.ISSUED, 0, requestedAt, requestedAt.plus(LIFETIME), requestedAt, requestedAt,
                null, null, null, null, null, 0L));
    }

    public static HandoverTokenRequestId requestId(final long seed) {
        return new HandoverTokenRequestId(new UUID(0L, seed));
    }
}
