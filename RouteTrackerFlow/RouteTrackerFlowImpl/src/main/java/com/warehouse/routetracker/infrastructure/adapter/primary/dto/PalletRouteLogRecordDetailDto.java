package com.warehouse.routetracker.infrastructure.adapter.primary.dto;

import java.time.LocalDateTime;

public record PalletRouteLogRecordDetailDto(Long id,
                                            String description,
                                            PalletStatusDto palletStatus,
                                            String details,
                                            UserIdDto userId,
                                            DepartmentIdDto departmentId,
                                            LocalDateTime timestamp) {
}
