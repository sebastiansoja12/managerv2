package com.warehouse.deliverynetwork.infrastructure.adapter.primary.spreadsheet;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InvalidDeliveryNetworkSpreadsheetException extends ProblemDetailsException {

    public InvalidDeliveryNetworkSpreadsheetException(final String message) {
        super(ProblemCode.INVALID_DELIVERY_NETWORK_SPREADSHEET, 400, message);
    }

    public InvalidDeliveryNetworkSpreadsheetException(final String message, final Throwable cause) {
        super(ProblemCode.INVALID_DELIVERY_NETWORK_SPREADSHEET, 400, message);
        initCause(cause);
    }
}
