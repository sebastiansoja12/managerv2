package com.warehouse.deliveryreject.application.port.primary.result;

import java.util.List;

import com.warehouse.deliveryreject.domain.vo.DeliveryRejectResponseDetails;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryRejectResponse(List<DeliveryRejectResponseDetails> deliveryRejectResponseDetails,
                                     DeviceInformation deviceInformation) {
}
