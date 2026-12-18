package com.warehouse.deliverycollect.api.dto;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;

public record DeliveryCollectRequestDto(ProcessId processId, List<CollectDetailDto> collectDetails) {
}
