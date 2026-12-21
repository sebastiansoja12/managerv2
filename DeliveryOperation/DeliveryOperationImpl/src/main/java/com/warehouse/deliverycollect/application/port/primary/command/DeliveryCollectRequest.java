package com.warehouse.deliverycollect.application.port.primary.command;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;

public record DeliveryCollectRequest(ProcessId processId, List<CollectDetail> collectDetails) {
}
