package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.util.List;

public record PalletRouteLogRecordDto(ProcessIdDto processId,
                                      PalletIdDto palletId,
                                      List<PalletRouteLogRecordDetailDto> palletRouteLogRecordDetails) {
}
