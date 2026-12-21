package com.warehouse.process.application.listener;

import com.warehouse.process.api.event.snapshot.CommunicationLogReadModelData;
import com.warehouse.process.api.event.snapshot.ProcessDeviceReadModelData;
import com.warehouse.process.api.event.snapshot.ProcessReadModelData;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public abstract class ProcessReadModelDataMapper {

    public static ProcessReadModelData map(final ProcessLogSnapshot snapshot) {
        return new ProcessReadModelData(snapshot.processId(), snapshot.request(), snapshot.response(),
                snapshot.status(), snapshot.faultDescription(), map(snapshot.deviceInformation()),
                snapshot.createdAt(), snapshot.modifiedAt(),
                snapshot.communicationLogs().stream().map(ProcessReadModelDataMapper::map).toList());
    }

    private static ProcessDeviceReadModelData map(final DeviceInformation deviceInformation) {
        if (deviceInformation == null) {
            return null;
        }
        return new ProcessDeviceReadModelData(deviceInformation.deviceId(), deviceInformation.departmentCode(),
                deviceInformation.userId(), deviceInformation.deviceType(), deviceInformation.deviceUserType(),
                deviceInformation.version());
    }

    private static CommunicationLogReadModelData map(final CommunicationLogState log) {
        return new CommunicationLogReadModelData(log.communicationLogId(), log.exchangeType(), log.processType(),
                log.sourceService(), log.targetService(), log.deviceId(), log.departmentCode(), log.createdBy(),
                log.updatedBy(), log.request(), log.response(), log.contentFormat(), log.outcome(), log.problemCode(),
                log.faultDescription(), log.startedAt(), log.finishedAt(), log.createdAt(), log.updatedAt(),
                log.traceId());
    }
}
