package com.warehouse.process.infrastructure.adapter.secondary.mapper;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ProcessLogState;
import com.warehouse.process.infrastructure.adapter.secondary.entity.CommunicationLogBaseEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.DeviceInformationEmbeddable;
import com.warehouse.process.infrastructure.adapter.secondary.entity.ProcessLogBaseEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.CommunicationLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.ProcessLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.CommunicationLogWriteEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.ProcessLogWriteEntity;

public class ProcessLogEntityMapper {

    public ProcessLogWriteEntity toWriteEntity(final ProcessLogState state) {
        final ProcessLogWriteEntity parent = ProcessLogWriteEntity.builder()
                .processId(state.processId())
                .request(state.request())
                .response(state.response())
                .status(state.status())
                .faultDescription(state.faultDescription())
                .deviceInformation(toEmbeddable(state.deviceInformation()))
                .createdAt(state.createdAt())
                .modifiedAt(state.modifiedAt())
                .version(state.version())
                .build();
        state.communicationLogs().forEach(log -> parent.addCommunicationLog(CommunicationLogWriteEntity.builder()
                .processLog(parent)
                .communicationLogId(log.communicationLogId())
                .exchangeType(log.exchangeType())
                .processType(log.processType())
                .sourceService(log.sourceService())
                .targetService(log.targetService())
                .deviceId(log.deviceId())
                .departmentCode(log.departmentCode())
                .createdBy(log.createdBy())
                .updatedBy(log.updatedBy())
                .request(log.request())
                .response(log.response())
                .contentFormat(log.contentFormat())
                .outcome(log.outcome())
                .problemCode(log.problemCode())
                .faultDescription(log.faultDescription())
                .startedAt(log.startedAt())
                .finishedAt(log.finishedAt())
                .createdAt(log.createdAt())
                .updatedAt(log.updatedAt())
                .traceId(log.traceId())
                .build()));
        return parent;
    }

    public ProcessLog toProcessLog(final ProcessLogWriteEntity entity) {
        return ProcessLog.rehydrate(new ProcessLogState(entity.getProcessId(), entity.getRequest(),
                entity.getResponse(), entity.getStatus(), entity.getFaultDescription(),
                toDeviceInformation(entity.getDeviceInformation()), entity.getCreatedAt(), entity.getModifiedAt(),
                toStates(entity.getCommunicationLogs()), entity.getVersion()));
    }

    public ProcessLogReadEntity toReadEntity(final ProcessLogSnapshot snapshot) {
        final ProcessLogReadEntity parent = ProcessLogReadEntity.builder()
                .processId(snapshot.processId())
                .request(snapshot.request())
                .response(snapshot.response())
                .status(snapshot.status())
                .faultDescription(snapshot.faultDescription())
                .deviceInformation(toEmbeddable(snapshot.deviceInformation()))
                .createdAt(snapshot.createdAt())
                .modifiedAt(snapshot.modifiedAt())
                .build();
        snapshot.communicationLogs().forEach(log -> parent.addCommunicationLog(CommunicationLogReadEntity.builder()
                .processLog(parent)
                .communicationLogId(log.communicationLogId())
                .exchangeType(log.exchangeType())
                .processType(log.processType())
                .sourceService(log.sourceService())
                .targetService(log.targetService())
                .deviceId(log.deviceId())
                .departmentCode(log.departmentCode())
                .createdBy(log.createdBy())
                .updatedBy(log.updatedBy())
                .request(log.request())
                .response(log.response())
                .contentFormat(log.contentFormat())
                .outcome(log.outcome())
                .problemCode(log.problemCode())
                .faultDescription(log.faultDescription())
                .startedAt(log.startedAt())
                .finishedAt(log.finishedAt())
                .createdAt(log.createdAt())
                .updatedAt(log.updatedAt())
                .traceId(log.traceId())
                .build()));
        return parent;
    }

    public ProcessLogSnapshot toSnapshot(final ProcessLogBaseEntity entity,
                                         final Collection<? extends CommunicationLogBaseEntity> communicationLogs) {
        return new ProcessLogSnapshot(entity.getProcessId(), entity.getRequest(), entity.getResponse(),
                entity.getStatus(), entity.getFaultDescription(), toDeviceInformation(entity.getDeviceInformation()),
                entity.getCreatedAt(), entity.getModifiedAt(), toStates(communicationLogs));
    }

    private List<CommunicationLogState> toStates(final Collection<? extends CommunicationLogBaseEntity> entities) {
        return entities.stream()
                .sorted(Comparator.comparing(CommunicationLogBaseEntity::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(log -> new CommunicationLogState(log.getCommunicationLogId(), log.getExchangeType(),
                        log.getProcessType(), log.getSourceService(), log.getTargetService(), log.getDeviceId(),
                        log.getDepartmentCode(), log.getCreatedBy(), log.getUpdatedBy(), log.getRequest(),
                        log.getResponse(), log.getContentFormat(), log.getOutcome(), log.getProblemCode(),
                        log.getFaultDescription(), log.getStartedAt(), log.getFinishedAt(), log.getCreatedAt(),
                        log.getUpdatedAt(), log.getTraceId()))
                .toList();
    }

    private DeviceInformationEmbeddable toEmbeddable(final DeviceInformation deviceInformation) {
        if (deviceInformation == null) {
            return null;
        }
        return new DeviceInformationEmbeddable(deviceInformation.departmentCode(), deviceInformation.deviceId(),
                deviceInformation.deviceType(), deviceInformation.deviceUserType(), deviceInformation.userId(),
                deviceInformation.version());
    }

    private DeviceInformation toDeviceInformation(final DeviceInformationEmbeddable entity) {
        if (entity == null) {
            return null;
        }
        return new DeviceInformation(entity.getDeviceId(), entity.getDepartmentCode(), entity.getUserId(),
                entity.getDeviceType(), entity.getDeviceUserType(), entity.getVersion());
    }
}
