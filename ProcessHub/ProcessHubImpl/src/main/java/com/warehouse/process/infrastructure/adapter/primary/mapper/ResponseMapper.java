package com.warehouse.process.infrastructure.adapter.primary.mapper;

import java.util.Comparator;
import java.util.List;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.infrastructure.dto.DepartmentCodeDto;
import com.warehouse.process.infrastructure.dto.DeviceIdDto;
import com.warehouse.process.infrastructure.dto.ProcessDetailsDto;
import com.warehouse.process.infrastructure.dto.ProcessIdDto;
import com.warehouse.process.infrastructure.dto.ProcessStatusDto;
import com.warehouse.process.infrastructure.dto.ProcessStepDto;
import com.warehouse.process.infrastructure.dto.UserIdDto;

public abstract class ResponseMapper {

    public static ProcessIdDto map(final ProcessId processId) {
        return new ProcessIdDto(processId.value());
    }

    public static ProcessDetailsDto map(final ProcessLogSnapshot processLog) {
        final DeviceInformation deviceInformation = processLog.deviceInformation();
        return new ProcessDetailsDto(
                map(processLog.processId()),
                processLog.status() != null ? ProcessStatusDto.valueOf(processLog.status().name()) : null,
                processLog.createdAt(),
                processLog.modifiedAt(),
                processLog.faultDescription(),
                deviceInformation != null && deviceInformation.deviceId() != null
                        ? new DeviceIdDto(deviceInformation.deviceId().value())
                        : null,
                deviceInformation != null ? map(deviceInformation.departmentCode()) : null,
                deviceInformation != null && deviceInformation.userId() != null
                        ? new UserIdDto(deviceInformation.userId().value())
                        : null,
                mapSteps(processLog));
    }

    private static List<ProcessStepDto> mapSteps(final ProcessLogSnapshot processLog) {
        return processLog.communicationLogs()
                .stream()
                .sorted(Comparator.comparing(CommunicationLogState::createdAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(detail -> new ProcessStepDto(
                        detail.startedAt(),
                        detail.createdAt(),
                        detail.exchangeType(),
                        detail.processType(),
                        detail.sourceService(),
                        detail.targetService(),
                        map(detail.departmentCode()),
                        detail.outcome(),
                        detail.problemCode(),
                        detail.faultDescription()))
                .toList();
    }

    private static DepartmentCodeDto map(final DepartmentCode departmentCode) {
        return departmentCode != null ? new DepartmentCodeDto(departmentCode.value()) : null;
    }
}
