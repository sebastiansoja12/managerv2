package com.warehouse.returning.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ClientReturnCreatedResponse;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestCodeRequest;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestConfirmationRequest;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestOperatorResponse;

public class ClientReturnRequestApiMapper {

    public RequestReturnCodeCommand map(final ReturnRequestCodeRequest request) {
        return new RequestReturnCodeCommand(new OperatorId(request.operatorId().value()),
                new TrackingNumber(request.trackingNumber().value().trim()), request.email());
    }

    public ConfirmReturnRequestCommand map(final ReturnRequestConfirmationRequest request) {
        return new ConfirmReturnRequestCommand(new OperatorId(request.operatorId().value()),
                new TrackingNumber(request.trackingNumber().value().trim()),
                new ReturnRequestCodeValue(request.code()),
                request.reasonCode() == null ? ReasonCode.NO_LONGER_NEEDED : ReasonCode.valueOf(request.reasonCode()));
    }

    public ReturnRequestOperatorResponse map(final ReturnRequestOperator operator) {
        return new ReturnRequestOperatorResponse(operator.operatorId(), operator.name());
    }

    public ClientReturnCreatedResponse map(final ClientReturnCreated created) {
        return new ClientReturnCreatedResponse(created.originalTrackingNumber(), created.returnTrackingNumber(),
                created.returnToken().value());
    }
}
