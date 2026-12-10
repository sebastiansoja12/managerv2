package com.warehouse.process.api.event.snapshot;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CommunicationLogReadModelData(CommunicationLogId communicationLogId,
                                            DeviceId deviceId,
                                            ProcessType processType,
                                            ServiceType serviceType,
                                            UserId createdBy,
                                            UserId updatedBy,
                                            DepartmentCode departmentCode,
                                            String sourceService,
                                            String targetService,
                                            String request,
                                            String response,
                                            Instant createdAt,
                                            Instant updatedAt,
                                            String faultDescription) {
}
