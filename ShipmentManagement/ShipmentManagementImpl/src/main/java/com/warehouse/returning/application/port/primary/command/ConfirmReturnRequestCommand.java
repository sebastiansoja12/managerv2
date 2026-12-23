package com.warehouse.returning.application.port.primary.command;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;

public record ConfirmReturnRequestCommand(TenantId operatorId,
                                          TrackingNumber trackingNumber,
                                          ReturnRequestCodeValue code,
                                          ReasonCode reasonCode) {
}
