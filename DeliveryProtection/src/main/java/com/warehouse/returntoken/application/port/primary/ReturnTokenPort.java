package com.warehouse.returntoken.application.port.primary;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;

public interface ReturnTokenPort {
    ReturnTokenResponse signWith(final ReturnTokenRequest request);

    ReturnTokenVerification verify(final ReturnTokenCodeCommand command);

    void redeem(final ReturnTokenCodeCommand command);

    ReturnToken getReturnToken(final ShipmentId shipmentId, final OperatorId operatorId);
}
