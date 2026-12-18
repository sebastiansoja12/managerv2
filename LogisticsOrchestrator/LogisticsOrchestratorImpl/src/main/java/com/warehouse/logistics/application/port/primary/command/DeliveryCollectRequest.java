package com.warehouse.logistics.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.domain.vo.CollectDetail;

import java.util.List;

public record DeliveryCollectRequest(ProcessId processId, List<CollectDetail> trackingNumbers) {
}
