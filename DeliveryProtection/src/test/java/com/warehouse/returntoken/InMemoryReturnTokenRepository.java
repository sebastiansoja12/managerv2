package com.warehouse.returntoken;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.model.ReturnToken;

class InMemoryReturnTokenRepository implements ReturnTokenRepository {

    private final List<ReturnToken> returnTokens = new ArrayList<>();

    @Override
    public Optional<ReturnToken> findActiveByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return returnTokens.stream()
                .filter(returnToken -> returnToken.getShipmentId().equals(shipmentId))
                .filter(returnToken -> returnToken.getOperatorId().equals(operatorId))
                .filter(returnToken -> ReturnTokenStatus.ISSUED.equals(returnToken.getStatus()))
                .findFirst();
    }

    @Override
    public Optional<ReturnToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return returnTokens.stream()
                .filter(returnToken -> returnToken.getShipmentId().equals(shipmentId))
                .filter(returnToken -> returnToken.getOperatorId().equals(operatorId))
                .max(Comparator.comparing(ReturnToken::getCreatedAt));
    }

    @Override
    public boolean existsActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                        final OperatorId operatorId) {
        return returnTokens.stream()
                .filter(returnToken -> returnToken.getDepartmentId().equals(departmentId))
                .filter(returnToken -> returnToken.getOperatorId().equals(operatorId))
                .filter(returnToken -> returnToken.getTokenDigest().equals(tokenDigest))
                .anyMatch(returnToken -> ReturnTokenStatus.ISSUED.equals(returnToken.getStatus()));
    }

    @Override
    public Optional<ReturnToken> findActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                                    final OperatorId operatorId) {
        return returnTokens.stream()
                .filter(returnToken -> returnToken.getDepartmentId().equals(departmentId))
                .filter(returnToken -> returnToken.getOperatorId().equals(operatorId))
                .filter(returnToken -> returnToken.getTokenDigest().equals(tokenDigest))
                .filter(returnToken -> ReturnTokenStatus.ISSUED.equals(returnToken.getStatus()))
                .findFirst();
    }

    @Override
    public Optional<ReturnToken> findLatestRedeemedByDigest(final DepartmentId departmentId,
                                                            final String tokenDigest,
                                                            final OperatorId operatorId) {
        return returnTokens.stream()
                .filter(returnToken -> returnToken.getDepartmentId().equals(departmentId))
                .filter(returnToken -> returnToken.getOperatorId().equals(operatorId))
                .filter(returnToken -> returnToken.getTokenDigest().equals(tokenDigest))
                .filter(returnToken -> ReturnTokenStatus.CONSUMED.equals(returnToken.getStatus()))
                .max(Comparator.comparing(ReturnToken::getConsumedAt));
    }

    @Override
    public void createOrUpdate(final ReturnToken returnToken) {
        if (!returnTokens.contains(returnToken)) {
            returnTokens.add(returnToken);
        }
    }

    List<ReturnToken> all() {
        return returnTokens;
    }
}
