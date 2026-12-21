package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import com.warehouse.deliveryreturn.application.port.secondary.ReturnTokenServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;

public class ReturnTokenServiceMockAdapter implements ReturnTokenServicePort {

    private static final String TOKEN = "12345";

    @Override
    public ReturnTokenValidationResult validate(final ReturnTokenValidationRequest request) {
        if (request.returnToken() != null && TOKEN.equals(request.returnToken().value())) {
            return ReturnTokenValidationResult.valid(request.shipmentId());
        }
        return ReturnTokenValidationResult.invalid(request.shipmentId());
    }
}
