package com.warehouse.returning.application.port.primary.command;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record RequestReturnCodeCommand(OperatorId operatorId, TrackingNumber trackingNumber, String email) {
}
