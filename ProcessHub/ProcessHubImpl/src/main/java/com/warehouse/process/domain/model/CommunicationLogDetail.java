package com.warehouse.process.domain.model;

import java.time.Instant;
import java.util.UUID;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.CommunicationLogId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ServiceExchange;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public class CommunicationLogDetail {

    private final CommunicationLogId communicationLogId;
    private final ProcessType processType;
    private final ServiceType serviceType;
    private final Instant createdAt;
    private DeviceId deviceId;
    private UserId createdBy;
    private UserId updatedBy;
    private DepartmentCode departmentCode;
    private String sourceService;
    private String targetService;
    private String request;
    private String response;
    private Instant updatedAt;
    private String faultDescription;

    private CommunicationLogDetail(final CommunicationLogState state) {
        this.communicationLogId = state.communicationLogId();
        this.processType = state.processType();
        this.serviceType = state.serviceType();
        this.createdAt = state.createdAt();
        this.deviceId = state.deviceId();
        this.createdBy = state.createdBy();
        this.updatedBy = state.updatedBy();
        this.departmentCode = state.departmentCode();
        this.sourceService = state.sourceService();
        this.targetService = state.targetService();
        this.request = state.request();
        this.response = state.response();
        this.updatedAt = state.updatedAt();
        this.faultDescription = state.faultDescription();
    }

    static CommunicationLogDetail open(final ProcessType processType,
                                       final ServiceType serviceType,
                                       final Instant now) {
        final CommunicationLogId id = new CommunicationLogId(UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE);
        return new CommunicationLogDetail(new CommunicationLogState(id, null, processType, serviceType, null, null,
                null, null, null, null, null, now, now, null));
    }

    static CommunicationLogDetail rehydrate(final CommunicationLogState state) {
        return new CommunicationLogDetail(state);
    }

    void registerShipmentUpdate(final ShipmentUpdated shipmentUpdated, final Instant now) {
        this.deviceId = shipmentUpdated.deviceId();
        this.departmentCode = shipmentUpdated.departmentCode();
        registerExchange(shipmentUpdated.sourceService(), shipmentUpdated.targetService(), shipmentUpdated.createdBy(),
                shipmentUpdated.request(), shipmentUpdated.response(), null, now);
    }

    void registerExchange(final ServiceExchange exchange, final UserId registeredBy, final Instant now) {
        registerExchange(name(exchange.sourceServiceType()), name(exchange.targetServiceType()), registeredBy,
                exchange.request(), exchange.response(), exchange.faultDescription(), now);
    }

    void registerDeviceValidation(final DeviceValidation deviceValidation, final UserId validatedBy, final Instant now) {
        this.deviceId = deviceValidation.deviceId();
        registerExchange(name(deviceValidation.sourceServiceType()), name(deviceValidation.targetServiceType()),
                validatedBy, deviceValidation.request(), deviceValidation.response(),
                deviceValidation.faultDescription(), now);
    }

    void registerExchange(final String sourceService,
                          final String targetService,
                          final UserId registeredBy,
                          final String request,
                          final String response,
                          final String faultDescription,
                          final Instant now) {
        this.sourceService = sourceService;
        this.targetService = targetService;
        this.createdBy = registeredBy;
        this.updatedBy = registeredBy;
        this.request = request;
        this.response = response;
        this.faultDescription = faultDescription;
        this.updatedAt = now;
    }

    CommunicationLogState state() {
        return new CommunicationLogState(communicationLogId, deviceId, processType, serviceType, createdBy, updatedBy,
                departmentCode, sourceService, targetService, request, response, createdAt, updatedAt,
                faultDescription);
    }

    private static String name(final ServiceType serviceType) {
        return serviceType != null ? serviceType.name() : null;
    }
}
