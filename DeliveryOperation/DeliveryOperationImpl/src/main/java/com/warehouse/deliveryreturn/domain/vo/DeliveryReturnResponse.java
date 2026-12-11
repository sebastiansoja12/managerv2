package com.warehouse.deliveryreturn.domain.vo;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryReturnResponse(ProcessId processId,
                                     DeviceInformation deviceInformation,
                                     List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails) {
}
