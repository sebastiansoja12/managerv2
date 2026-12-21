package com.warehouse.mcp.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ExchangeOutcome;
import com.warehouse.commonassets.enumeration.ExchangeType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;

public record ProcessStep(Instant startedAt,
                          Instant createdAt,
                          ExchangeType exchangeType,
                          ProcessType processType,
                          ServiceType sourceService,
                          ServiceType targetService,
                          String departmentCode,
                          ExchangeOutcome outcome,
                          ProblemCode problemCode,
                          String faultDescription) {
}
