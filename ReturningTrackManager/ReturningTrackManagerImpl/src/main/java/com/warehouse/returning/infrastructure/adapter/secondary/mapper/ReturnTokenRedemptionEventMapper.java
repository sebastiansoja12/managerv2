package com.warehouse.returning.infrastructure.adapter.secondary.mapper;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.returning.api.event.ReturnTokenRedemptionRecordedIntegrationEvent;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

public final class ReturnTokenRedemptionEventMapper {

    private ReturnTokenRedemptionEventMapper() {
    }

    public static ReturnTokenRedemptionRecordedIntegrationEvent toEvent(final ProcessId processId,
                                                                        final ShipmentId shipmentId,
                                                                        final ReturnToken returnToken,
                                                                        final ReturnTokenValidation validation,
                                                                        final OperatorId operatorId,
                                                                        final Instant occurredAt) {
        final String response = validation.faultDescription() == null
                ? "ReturnTokenRedeemResponse{valid=%s}".formatted(validation.valid())
                : null;
        return new ReturnTokenRedemptionRecordedIntegrationEvent(
                UUID.randomUUID(),
                new com.warehouse.returning.api.identificator.ProcessId(processId.value()),
                new com.warehouse.returning.api.identificator.ShipmentId(shipmentId.value()),
                new com.warehouse.returning.api.identificator.OperatorId(operatorId.value()),
                "ReturnTokenRedeemRequest{shipmentId=%s, token=%s}".formatted(shipmentId.value(), returnToken),
                response,
                validation.faultDescription(),
                occurredAt);
    }
}
