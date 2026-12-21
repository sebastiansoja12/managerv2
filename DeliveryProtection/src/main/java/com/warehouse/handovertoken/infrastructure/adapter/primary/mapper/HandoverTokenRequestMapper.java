package com.warehouse.handovertoken.infrastructure.adapter.primary.mapper;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.HandoverTokenRedeemRequestDto;

public class HandoverTokenRequestMapper {

    public RedeemHandoverTokenCommand map(final HandoverTokenRedeemRequestDto redeemRequest,
                                          final OperatorId operatorId, final UserId userId) {
        final HandoverTokenCode code = redeemRequest.code() == null ? null
                : new HandoverTokenCode(redeemRequest.code());
        return new RedeemHandoverTokenCommand(new ShipmentId(redeemRequest.shipmentId().value()), code, operatorId,
                userId);
    }
}
