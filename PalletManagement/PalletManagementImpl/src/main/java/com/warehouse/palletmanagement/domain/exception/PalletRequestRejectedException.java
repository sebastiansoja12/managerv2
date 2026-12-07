package com.warehouse.palletmanagement.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PalletRequestRejectedException extends ProblemDetailsException {

    public PalletRequestRejectedException(final int status, final String code, final String message) {
        super(ProblemCode.fromName(code, ProblemCode.PALLET_REQUEST_REJECTED), status, message);
    }
}
