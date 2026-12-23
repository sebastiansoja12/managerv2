package com.warehouse.returning.application.port.primary.command;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record RequestReturnCodeCommand(TenantId operatorId, TrackingNumber trackingNumber, String email) {
}
