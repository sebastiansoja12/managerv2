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
        return new CommunicationLogState(data.communicationLogId(), data.deviceId(), data.processType(),
                data.serviceType(), data.createdBy(), data.updatedBy(), data.departmentCode(), data.sourceService(),
                data.targetService(), data.request(), data.response(), data.createdAt(), data.updatedAt(),
                data.faultDescription());
    }
}
