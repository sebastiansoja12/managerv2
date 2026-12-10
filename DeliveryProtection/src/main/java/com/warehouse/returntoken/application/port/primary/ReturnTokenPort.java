package com.warehouse.returntoken.application.port.primary;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import java.util.List;

import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenLookupCommand;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookup;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;

public interface ReturnTokenPort {
    ReturnTokenResponse signWith(final ReturnTokenRequest request);

    ReturnTokenVerification verify(final ReturnTokenCodeCommand command);

    ReturnTokenLookup lookup(final ReturnTokenLookupCommand command);

    void redeem(final ReturnTokenCodeCommand command);

    ReturnToken getReturnToken(final ShipmentId shipmentId, final OperatorId operatorId);

    List<ReturnPackageResponse> issue(final IssueReturnTokensCommand command);

    void revoke(final RevokeReturnTokensCommand command);
}
