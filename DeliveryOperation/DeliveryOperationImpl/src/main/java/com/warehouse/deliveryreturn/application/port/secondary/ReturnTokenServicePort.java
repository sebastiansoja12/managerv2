package com.warehouse.deliveryreturn.application.port.secondary;

import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;

public interface ReturnTokenServicePort {
    ReturnTokenValidationResult validate(final ReturnTokenValidationRequest request);
}
