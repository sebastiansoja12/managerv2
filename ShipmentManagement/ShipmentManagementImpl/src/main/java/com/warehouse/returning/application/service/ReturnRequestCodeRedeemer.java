package com.warehouse.returning.application.service;

import java.time.Instant;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.model.ReturnRequestCode;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;

public class ReturnRequestCodeRedeemer {

    private final ReturnRequestCodeRepository returnRequestCodeRepository;
    private final ReturnRequestCodePolicy returnRequestCodePolicy;

    public ReturnRequestCodeRedeemer(final ReturnRequestCodeRepository returnRequestCodeRepository,
                                     final ReturnRequestCodePolicy returnRequestCodePolicy) {
        this.returnRequestCodeRepository = returnRequestCodeRepository;
        this.returnRequestCodePolicy = returnRequestCodePolicy;
    }

    public void redeem(final ShipmentId shipmentId, final ReturnRequestCodeValue providedValue, final Instant now) {
        final ReturnRequestCode code = returnRequestCodeRepository.findActive(shipmentId, now)
                .orElseThrow(ReturnRequestCodeExpiredException::new);
        try {
            code.redeem(providedValue, now, returnRequestCodePolicy);
        } finally {
            returnRequestCodeRepository.save(code);
        }
    }
}
