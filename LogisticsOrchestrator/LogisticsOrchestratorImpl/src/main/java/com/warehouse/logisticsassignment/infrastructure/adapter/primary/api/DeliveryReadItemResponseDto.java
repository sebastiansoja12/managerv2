package com.warehouse.logisticsassignment.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

public record DeliveryReadItemResponseDto(String id,
                                          String shipmentId,
                                          String trackingNumber,
                                          String targetType,
                                          String targetId,
                                          String type,
                                          String deliveryStatus,
                                          String lifecycleStatus,
                                          String originDepartmentId,
                                          String destinationDepartmentId,
                                          String currentDepartmentId,
                                          String method,
                                          int stepCount,
                                          LocalDateTime createdAt,
                                          LocalDateTime deliveredAt,
                                          String supplierId,
                                          String lastStepStatus) {
}
