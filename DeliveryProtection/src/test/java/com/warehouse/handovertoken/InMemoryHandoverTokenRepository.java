package com.warehouse.handovertoken;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.vo.HandoverTokenState;

class InMemoryHandoverTokenRepository implements HandoverTokenRepository {

    private final Map<HandoverTokenId, HandoverTokenState> storedStates = new LinkedHashMap<>();

    @Override
    public boolean existsByRequestId(final HandoverTokenRequestId requestId) {
        return all().stream().anyMatch(handoverToken -> handoverToken.getRequestId().equals(requestId));
    }

    @Override
    public boolean existsRequestedAfter(final ShipmentId shipmentId, final OperatorId operatorId,
                                        final Instant requestedAt) {
        return findLatestByShipmentId(shipmentId, operatorId)
                .filter(handoverToken -> handoverToken.getRequestedAt().isAfter(requestedAt))
                .isPresent();
    }

    @Override
    public Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return all().stream()
                .filter(handoverToken -> handoverToken.getShipmentId().equals(shipmentId))
                .filter(handoverToken -> handoverToken.getOperatorId().equals(operatorId))
                .max(Comparator.comparing(HandoverToken::getRequestedAt));
    }

    @Override
    public void createOrUpdate(final HandoverToken handoverToken) {
        storedStates.put(handoverToken.getHandoverTokenId(), handoverToken.state());
    }

    List<HandoverToken> all() {
        return storedStates.values().stream().map(HandoverToken::rehydrate).toList();
    }
}
