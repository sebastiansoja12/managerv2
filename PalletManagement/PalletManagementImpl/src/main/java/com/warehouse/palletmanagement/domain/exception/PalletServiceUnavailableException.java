package com.warehouse.palletmanagement.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PalletServiceUnavailableException extends ProblemDetailsException {

    public PalletServiceUnavailableException(final String message) {
        super(ProblemCode.PALLET_SERVICE_UNAVAILABLE, 503, message);
    }
}
