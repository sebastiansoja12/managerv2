package com.warehouse.process.infrastructure.adapter.primary.mapper;

import com.warehouse.process.api.event.snapshot.CommunicationLogReadModelData;
import com.warehouse.process.api.event.snapshot.ProcessDeviceReadModelData;
import com.warehouse.process.api.event.snapshot.ProcessReadModelData;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public abstract class ProcessReadModelSnapshotMapper {

    public static ProcessLogSnapshot map(final ProcessReadModelData data) {
        return new ProcessLogSnapshot(data.processId(), data.request(), data.response(), data.status(),
                data.faultDescription(), map(data.deviceInformation()), data.createdAt(), data.modifiedAt(),
                data.communicationLogs().stream().map(ProcessReadModelSnapshotMapper::map).toList());
    }

    private static DeviceInformation map(final ProcessDeviceReadModelData data) {
        if (data == null) {
            return null;
        }
        return new DeviceInformation(data.deviceId(), data.departmentCode(), data.userId(), data.deviceType(),
                data.deviceUserType(), data.version());
    }

    private static CommunicationLogState map(final CommunicationLogReadModelData data) {
        return new CommunicationLogState(data.communicationLogId(), data.exchangeType(), data.processType(),
                data.sourceService(), data.targetService(), data.deviceId(), data.departmentCode(), data.createdBy(),
                data.updatedBy(), data.request(), data.response(), data.contentFormat(), data.outcome(),
                data.problemCode(), data.faultDescription(), data.startedAt(), data.finishedAt(), data.createdAt(),
                data.updatedAt(), data.traceId());
    }
}
