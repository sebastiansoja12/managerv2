package com.warehouse.deliverymissed.application.port.primary.result;

import java.util.List;

import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryMissedResponse(List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails,
                                   DeviceInformation deviceInformation) {
}
