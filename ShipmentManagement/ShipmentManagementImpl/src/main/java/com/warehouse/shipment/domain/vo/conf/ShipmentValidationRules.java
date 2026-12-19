package com.warehouse.shipment.domain.vo.conf;

import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.CustomerReference;

public record ShipmentValidationRules(
        boolean validateAddressData,
        boolean preventDuplicateTracking,
        boolean requireSenderReference,
        boolean validatePostalCode
) {

    public static ShipmentValidationRules defaults() {
        return new ShipmentValidationRules(true, true, false, true);
    }


    public Result<Void, ErrorCode> validateSenderReference(final CustomerReference customerReference) {
        if (this.requireSenderReference && customerReference == null) {
            return Result.failure(ErrorCode.SENDER_REFERENCE_REQUIRED);
        }
        return Result.success();
    }
}
