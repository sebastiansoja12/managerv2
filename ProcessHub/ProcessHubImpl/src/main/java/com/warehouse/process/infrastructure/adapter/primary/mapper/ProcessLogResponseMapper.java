package com.warehouse.process.infrastructure.adapter.primary.mapper;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.infrastructure.adapter.primary.api.CommunicationLogResponseApi;
import com.warehouse.process.infrastructure.adapter.primary.api.DeviceInformationResponseApi;
import com.warehouse.process.infrastructure.adapter.primary.api.ProcessLogResponseApi;

public abstract class ProcessLogResponseMapper {

    public static ProcessLogResponseApi map(final ProcessLogSnapshot processLog, final Function<UserId, String> usernames) {
        return new ProcessLogResponseApi(
                processLog.processId().value().toString(),
                processLog.request(),
                processLog.response(),
                processLog.createdAt(),
                processLog.modifiedAt(),
                processLog.status() != null ? processLog.status().name() : null,
                processLog.faultDescription(),
                map(processLog.deviceInformation(), usernames),
                processLog.communicationLogs()
                        .stream()
                        .sorted(Comparator.comparing(CommunicationLogState::createdAt,
                                Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                        .map(detail -> map(detail, usernames))
                        .toList()
        );
    }

    public static List<ProcessLogResponseApi> map(final List<ProcessLogSnapshot> processLogs, final Function<UserId, String> usernames) {
        return processLogs.stream().map(processLog -> map(processLog, usernames)).toList();
    }

    private static DeviceInformationResponseApi map(final DeviceInformation deviceInformation, final Function<UserId, String> usernames) {
        if (deviceInformation == null) {
            return null;
        }

        return new DeviceInformationResponseApi(
                value(deviceInformation.deviceId()),
                value(deviceInformation.departmentCode()),
                value(deviceInformation.userId()),
                username(deviceInformation.userId(), usernames),
                deviceInformation.deviceType() != null ? deviceInformation.deviceType().name() : null,
                deviceInformation.deviceUserType() != null ? deviceInformation.deviceUserType().name() : null,
                deviceInformation.version()
        );
    }

    private static CommunicationLogResponseApi map(final CommunicationLogState detail, final Function<UserId, String> usernames) {
        return new CommunicationLogResponseApi(
                detail.communicationLogId() != null ? detail.communicationLogId().value() : null,
                value(detail.deviceId()),
                detail.processType() != null ? detail.processType().name() : null,
                detail.serviceType() != null ? detail.serviceType().name() : null,
                value(detail.createdBy()),
                value(detail.updatedBy()),
                username(detail.createdBy(), usernames),
                username(detail.updatedBy(), usernames),
                value(detail.departmentCode()),
                detail.sourceService(),
                detail.targetService(),
                detail.request(),
                detail.response(),
                detail.createdAt(),
                detail.updatedAt(),
                detail.faultDescription()
        );
    }

    private static String value(final DeviceId deviceId) {
        return deviceId != null ? deviceId.value() : null;
    }

    private static String value(final DepartmentCode departmentCode) {
        return departmentCode != null ? departmentCode.value() : null;
    }

    private static String username(final UserId userId, final Function<UserId, String> usernames) {
        return userId != null ? usernames.apply(userId) : null;
    }

    private static Long value(final UserId userId) {
        return userId != null ? userId.value() : null;
    }
}
