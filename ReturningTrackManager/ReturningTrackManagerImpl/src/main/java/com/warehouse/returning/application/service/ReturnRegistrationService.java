package com.warehouse.returning.application.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ShipmentId;

public class ReturnRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(ReturnRegistrationService.class);

    private final ReturnProcessingService returnProcessingService;
    private final ReturnTokenServicePort returnTokenServicePort;

    public ReturnRegistrationService(final ReturnProcessingService returnProcessingService,
                                     final ReturnTokenServicePort returnTokenServicePort) {
        this.returnProcessingService = returnProcessingService;
        this.returnTokenServicePort = returnTokenServicePort;
    }

    public List<IssuedReturnToken> register(final List<ReturnPackage> returnPackages) {
        if (returnPackages.isEmpty()) {
            return List.of();
        }
        if (returnPackages.stream().anyMatch(returnPackage -> returnPackage.getReturnShipmentId() == null)) {
            throw new ReturnTokenIssuanceException("Return token requires a return shipment");
        }
        final List<ShipmentId> returnShipmentIds = returnPackages.stream()
                .map(ReturnPackage::getReturnShipmentId)
                .toList();
        try {
            final List<IssuedReturnToken> issuedTokens = returnTokenServicePort.issue(returnPackages);
            final Map<ShipmentId, ReturnToken> returnTokens = issuedTokens.stream()
                    .collect(Collectors.toMap(IssuedReturnToken::shipmentId, IssuedReturnToken::returnToken,
                            (first, second) -> second));
            if (!returnTokens.keySet().containsAll(returnShipmentIds)) {
                throw new ReturnTokenIssuanceException("Return tokens were not issued for every return");
            }
            returnPackages.forEach(returnPackage -> returnPackage.assignReturnToken(
                    returnTokens.get(returnPackage.getReturnShipmentId())));
            returnProcessingService.registerAll(returnPackages);
            return issuedTokens;
        } catch (final RuntimeException exception) {
            compensate(returnShipmentIds, exception);
            throw exception;
        }
    }

    private void compensate(final List<ShipmentId> shipmentIds, final RuntimeException failure) {
        try {
            returnTokenServicePort.revoke(shipmentIds);
            log.warn("Return registration rolled back, revoked return tokens of {} shipments", shipmentIds.size());
        } catch (final RuntimeException compensationFailure) {
            failure.addSuppressed(compensationFailure);
            log.error("Compensation failed, return tokens of shipments {} must be revoked manually",
                    shipmentIds.stream().map(ShipmentId::value).toList(), compensationFailure);
        }
    }
}
