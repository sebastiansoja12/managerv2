package com.warehouse.process.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.process.application.port.primary.command.InitializeProcessCommand;
import com.warehouse.process.application.port.primary.command.RegisterServiceExchangeCommand;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.vo.ServiceExchange;
import com.warehouse.process.domain.vo.ShipmentUpdated;
import com.warehouse.process.infrastructure.event.ServiceCommunicationEvent;
import com.warehouse.process.infrastructure.dto.*;

public abstract class RequestMapper {

    public static InitializeProcessCommand map(final InitializeProcessRequestDto request, final OperatorId operatorId) {
        return new InitializeProcessCommand(request.request(), map(request.deviceInformation(), operatorId));
    }

    public static DeviceInformation map(final DeviceInformationDto deviceInformation, final OperatorId operatorId) {
        final DeviceId deviceId = new DeviceId(deviceInformation.deviceId().value());
        final String version = deviceInformation.version();
        final DepartmentCode departmentCode = new DepartmentCode(deviceInformation.departmentCode().value());
        final UserId userId = new UserId(deviceInformation.userId().value());
        final String deviceType = deviceInformation.deviceType().name();
        final String deviceUserType = deviceInformation.deviceUserType().name();
        return new DeviceInformation(deviceId, departmentCode, userId, DeviceType.valueOf(deviceType),
                DeviceUserType.valueOf(deviceUserType), version);
    }

    public static ProcessStatus map(final ProcessStatusDto processStatus) {
        return ProcessStatus.valueOf(processStatus.name());
    }

    public static ProcessId map(final ProcessLogId processLogId) {
        return new ProcessId(processLogId.value());
    }

    public static ShipmentUpdated map(final ShipmentUpdateDto shipmentUpdate, final TraceId traceId) {
        return new ShipmentUpdated(new ShipmentId(shipmentUpdate.shipmentId().value()),
                new DeviceId(shipmentUpdate.deviceId().value()),
                new UserId(shipmentUpdate.createdBy().value()),
                new DepartmentCode(shipmentUpdate.departmentCode().value()),
                new ServiceExchange(shipmentUpdate.sourceService(), shipmentUpdate.targetService(),
                        shipmentUpdate.processType(), shipmentUpdate.request(), shipmentUpdate.response(), null, null,
                        null, null, traceId));
    }

    public static RegisterServiceExchangeCommand map(final ServiceCommunicationEvent event, final TraceId traceId) {
        return new RegisterServiceExchangeCommand(event.getProcessLogId(), exchange(event, traceId));
    }

    public static ServiceExchange exchange(final ServiceCommunicationEvent event, final TraceId traceId) {
        return new ServiceExchange(event.getServiceType(), event.getTargetServiceType(), event.getProcessType(),
                event.getRequest(), event.getResponse(), event.getFaultDescription(), event.getProblemCode(),
                event.getStartedAt(), event.getFinishedAt(), traceId);
    }
}
