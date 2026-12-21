package com.warehouse.process.api.event.snapshot;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.commonassets.enumeration.ContentFormat;
import com.warehouse.commonassets.enumeration.ExchangeOutcome;
import com.warehouse.commonassets.enumeration.ExchangeType;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TraceId;
import com.warehouse.commonassets.identificator.UserId;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CommunicationLogReadModelData(CommunicationLogId communicationLogId,
                                            ExchangeType exchangeType,
                                            ProcessType processType,
                                            ServiceType sourceService,
                                            ServiceType targetService,
                                            DeviceId deviceId,
                                            DepartmentCode departmentCode,
                                            UserId createdBy,
                                            UserId updatedBy,
                                            String request,
                                            String response,
                                            ContentFormat contentFormat,
                                            ExchangeOutcome outcome,
                                            ProblemCode problemCode,
                                            String faultDescription,
                                            Instant startedAt,
                                            Instant finishedAt,
                                            Instant createdAt,
                                            Instant updatedAt,
                                            TraceId traceId) {
}
