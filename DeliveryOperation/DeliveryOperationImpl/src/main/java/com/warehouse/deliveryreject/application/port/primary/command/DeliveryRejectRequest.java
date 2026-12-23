package com.warehouse.deliveryreject.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryRejectRequest(ProcessId processId,
                                    List<DeliveryRejectDetails> deliveryRejectDetails,
                                    DeviceInformation deviceInformation) {
}
