package com.warehouse.returntoken.application.port.primary;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.application.service.ReturnTokenService;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.model.ReturnToken;

public class ReturnTokenPortImpl implements ReturnTokenPort {

    private static final Logger log = LoggerFactory.getLogger(ReturnTokenPortImpl.class);

    private final ReturnTokenService returnTokenService;

    public ReturnTokenPortImpl(final ReturnTokenService returnTokenService) {
        this.returnTokenService = returnTokenService;
    }

    @Override
    public ReturnTokenResponse signWith(final ReturnTokenRequest request) {
        request.checkAllShipmentsHaveCorrectDeliveryStatus();
        final List<ReturnPackageResponse> returnPackageResponses = new ArrayList<>();
        for (final ReturnPackageRequest returnPackageRequest : request.filterOutAllLockedShipments()) {
            returnPackageResponses.add(returnTokenService.sign(returnPackageRequest, request.operatorId(), request.userId()));
        }
        log.info("Generated return tokens for {} shipments", returnPackageResponses.size());
        return new ReturnTokenResponse(returnPackageResponses, request.supplierId());
    }

    @Override
    public ReturnTokenVerification verify(final ReturnTokenCodeCommand command) {
        return returnTokenService.verify(command);
    }

    @Override
    public void redeem(final ReturnTokenCodeCommand command) {
        returnTokenService.redeem(command);
    }

    @Override
    public ReturnToken getReturnToken(final ShipmentId shipmentId, final OperatorId operatorId) {
        return returnTokenService.findByShipmentId(shipmentId, operatorId);
    }
}
