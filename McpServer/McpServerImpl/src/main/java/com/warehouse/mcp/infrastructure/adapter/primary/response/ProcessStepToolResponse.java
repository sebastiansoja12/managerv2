package com.warehouse.mcp.infrastructure.adapter.primary.response;

public record ProcessStepToolResponse(String startedAt,
                                      String createdAt,
                                      String exchangeType,
                                      String processType,
                                      String sourceService,
                                      String targetService,
                                      String departmentCode,
                                      String outcome,
                                      String problemCode,
                                      String faultDescription) {
}
