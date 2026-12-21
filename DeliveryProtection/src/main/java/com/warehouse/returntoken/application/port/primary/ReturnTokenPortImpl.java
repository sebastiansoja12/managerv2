package com.warehouse.returntoken.application.port.primary;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenLookupCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.application.service.ReturnTokenService;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookup;

public class ReturnTokenPortImpl implements ReturnTokenPort {

    private static final Logger log = LoggerFactory.getLogger(ReturnTokenPortImpl.class);

    private final ReturnTokenService returnTokenService;

    public ReturnTokenPortImpl(final ReturnTokenService returnTokenService) {
        this.returnTokenService = returnTokenService;
    }

    @Override
    public ReturnTokenResponse signWith(final ReturnTokenRequest request) {
        request.checkAllShipmentsHaveCorrectDeliveryStatus();
        final List<ReturnPackageResponse> returnPackageResponses = request.filterOutAllLockedShipments()
                .stream()
                .map(returnPackageRequest -> returnTokenService.sign(returnPackageRequest, request.operatorId(),
                        request.userId()))
                .toList();
        log.info("Generated return tokens for {} shipments", returnPackageResponses.size());
        return new ReturnTokenResponse(returnPackageResponses, request.supplierId());
    }

    @Override
    public ReturnTokenVerification verify(final ReturnTokenCodeCommand command) {
        return returnTokenService.verify(command);
    }

    @Override
    public ReturnTokenLookup lookup(final ReturnTokenLookupCommand command) {
        return returnTokenService.lookup(command);
    }

    @Override
    public void redeem(final ReturnTokenCodeCommand command) {
        returnTokenService.redeem(command);
    }

    @Override
    public ReturnToken getReturnToken(final ShipmentId shipmentId, final OperatorId operatorId) {
        return returnTokenService.findByShipmentId(shipmentId, operatorId);
    }

    @Override
    public List<ReturnPackageResponse> issue(final IssueReturnTokensCommand command) {
        final List<ReturnPackageResponse> returnPackageResponses = returnTokenService.issueAll(command);
        log.info("Issued return tokens for {} returns", returnPackageResponses.size());
        return returnPackageResponses;
    }

    @Override
    public void revoke(final RevokeReturnTokensCommand command) {
        returnTokenService.revokeAll(command);
        log.info("Revoked return tokens of {} shipments", command.shipmentIds().size());
    }
}
